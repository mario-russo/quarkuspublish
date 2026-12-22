<template>
  <q-card>
    <PostHeader :avatar="avatar" :author="props.post.usuario" :date="post.dataPublicacao" />

    <q-card-section class="cursor-pointer">
      <p>{{ post.conteudo }}</p>
      <!-- <q-img v-if="avatar" :src="avatar" :ratio="16 / 9" /> -->
    </q-card-section>

    <PostStats
      :likes="totalLikes"
      :comments="totalComentarios"
      :shares="0"
      @click-comentario="clickComentario"
    />
    <q-separator />
    <div>
      <ComentarioCard :showcomentario="showcomentario" :comments="comentariosVisiveis" />
      <div v-if="showcomentario && carregandoComentarios" class="row justify-center q-py-sm">
        <q-spinner color="primary" size="24px" />
      </div>
      <div
        v-if="showcomentario && isFeed && temMaisComentarios && !carregandoComentarios"
        class="row justify-center q-pb-sm"
      >
        <q-btn
          flat
          dense
          size="sm"
          color="primary"
          label="Carregar mais comentários"
          @click="carregarMaisComentarios"
        />
      </div>
    </div>
    <div v-if="viewActions">
      <PostActions @comentario="salvaComentario" @curtir="curtiPublicacao" :curtida="curtiu"/>
    </div>
  </q-card>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue';

import PostHeader from './PostHeader.vue';
import PostStats from './PostStats.vue';
import PostActions from './PostActions.vue';
import ComentarioCard from '../ComentarioCard.vue';
import type { FeedItem, PostCardItem, Publicacao, comentarios } from './types';
import { buscaComentariosPorPublicacao, salveComents } from 'src/domain/comentarioService';
import { Notify } from 'quasar';
import { publishGetById } from 'src/domain/publishUser';
import { curtirPublicacao } from 'src/domain/CurtidaService';
import { useUsuarioStore } from 'src/stores/usuario-store';

const TAMANHO_PAGINA_COMENTARIOS = 10;

const props = withDefaults(
  defineProps<{
    post: PostCardItem;
    viewActions?: boolean;
  }>(),
  {
    viewActions: true,
  },
);
const { usuario } = useUsuarioStore();

const isFeedItem = (p: PostCardItem): p is FeedItem => 'totalLikes' in p;
const isFeed = computed(() => isFeedItem(props.post));

const avatar = computed(() => `https://i.pravatar.cc/150?img=${props.post.usuario.id}`);
const emit = defineEmits<{
  (e: 'salva-post', post: PostCardItem): void;
  (e: 'salva-like', post: PostCardItem): void;
}>();

const showcomentario = ref(false);
const comentariosCarregados = ref<comentarios[]>([]);
const comentariosPagina = ref(0);
const comentariosInicializados = ref(false);
const carregandoComentarios = ref(false);
const temMaisComentarios = ref(false);

const totalLikes = computed(() =>
  isFeedItem(props.post) ? props.post.totalLikes : props.post.likes.length,
);

const totalComentarios = computed(() =>
  isFeedItem(props.post) ? props.post.totalComentarios : props.post.comentarios.length,
);

const comentariosVisiveis = computed(() =>
  isFeedItem(props.post) ? comentariosCarregados.value : props.post.comentarios,
);

const carregarComentarios = async (pagina: number, substituir: boolean) => {
  if (carregandoComentarios.value) {
    return;
  }
  carregandoComentarios.value = true;
  try {
    const novos = await buscaComentariosPorPublicacao(
      props.post.publicacao_id,
      pagina,
      TAMANHO_PAGINA_COMENTARIOS,
    );
    comentariosCarregados.value = substituir
      ? novos
      : [...comentariosCarregados.value, ...novos];
    comentariosPagina.value = pagina;
    comentariosInicializados.value = true;
    temMaisComentarios.value =
      novos.length === TAMANHO_PAGINA_COMENTARIOS &&
      comentariosCarregados.value.length < totalComentarios.value;
  } catch (error) {
    console.error(error);
    Notify.create({
      type: 'negative',
      message: 'Erro ao carregar comentários',
      position: 'top-right',
    });
  } finally {
    carregandoComentarios.value = false;
  }
};

const carregarMaisComentarios = async () => {
  await carregarComentarios(comentariosPagina.value + 1, false);
};

const salvaComentario = async (e: string) => {
  try {
    await salveComents({
      conteudo: e,
      dataPublicacao: new Date(),
      publicacao_id: props.post.publicacao_id,
    });

    if (isFeedItem(props.post)) {
      const atualizado: FeedItem = {
        ...props.post,
        totalComentarios: props.post.totalComentarios + 1,
      };
      emit('salva-post', atualizado);
      if (showcomentario.value || comentariosInicializados.value) {
        await carregarComentarios(0, true);
      }
    } else {
      const post: Publicacao = await publishGetById(props.post.publicacao_id);
      emit('salva-post', post);
    }

    Notify.create({
      type: 'positive',
      message: 'Comentário enviado com sucesso!',
      position: 'top-right',
    });
  } catch (error) {
    console.error(error);
    Notify.create({
      type: 'negative',
      message: 'Erro ao enviar comentário ',
      position: 'top-right',
    });
  }
};

const clickComentario = async () => {
  showcomentario.value = !showcomentario.value;
  if (
    showcomentario.value &&
    isFeedItem(props.post) &&
    !comentariosInicializados.value &&
    props.post.totalComentarios > 0
  ) {
    await carregarComentarios(0, true);
  }
};

const curtiPublicacao = async () => {
  await curtirPublicacao({ publicacao_id: props.post.publicacao_id, usuario_id: 0 });
  if (isFeedItem(props.post)) {
    const jaCurtiu = props.post.curtidoPeloUsuario;
    const atualizado: FeedItem = {
      ...props.post,
      curtidoPeloUsuario: !jaCurtiu,
      totalLikes: Math.max(0, props.post.totalLikes + (jaCurtiu ? -1 : 1)),
    };
    emit('salva-like', atualizado);
  } else {
    const post: Publicacao = await publishGetById(props.post.publicacao_id);
    emit('salva-like', post);
  }
};

const curtiu = computed(() => {
  if (isFeedItem(props.post)) {
    return props.post.curtidoPeloUsuario ? 'blue' : '';
  }
  return props.post.likes.some((e) => e.usuario === usuario?.id) ? 'blue' : '';
});
</script>

<style scoped>
.q-card {
  border-radius: 8px;
}
</style>
