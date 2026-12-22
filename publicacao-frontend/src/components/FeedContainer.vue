<template>
  <Skelleton-card-post v-if="skeleton" />
  <div v-else class="row justify-center q-pt-md">
    <div class="col-12 col-md-8 col-lg-6">
      <CreatePost />

      <div class="flex justify-end q-mb-md">
        <q-select
          v-model="sortBy"
          :options="sortOptions"
          label="Ordenar por"
          outlined
          dense
          style="min-width: 150px"
        />
      </div>

      <q-card v-for="post in posts" :key="post.publicacao_id" class="q-mb-md">
        <PostCard
          :post="post"
          @salva-like="atualizaPublicacao"
          @salva-post="atualizaPublicacao"
        />
      </q-card>

      <div v-if="temMais" class="row justify-center q-my-md">
        <q-btn
          outline
          color="primary"
          label="Carregar mais publicações"
          :loading="carregandoMais"
          @click="carregarMais"
        />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import CreatePost from 'components/feed/CreatePost.vue';
import PostCard from 'components/feed/PostCard.vue';
import type { FeedItem, PostCardItem } from 'components/feed/types';
import { buscaFeedGlobal } from 'src/domain/feed/FeedGlobal';
import SkelletonCardPost from './SkeletonCardPost.vue';

const posts = ref<FeedItem[]>([]);

const pagina = ref(0);
const tamanho = ref(20);
const skeleton = ref(false);
const carregandoMais = ref(false);
const temMais = ref(true);

const sortBy = ref('recent');
const sortOptions = ['recent', 'popular', 'following'];

const loadingPage = async (reset = true) => {
  const response = await buscaFeedGlobal(pagina.value, tamanho.value);
  posts.value = reset ? response : [...posts.value, ...response];
  temMais.value = response.length === tamanho.value;
};

const carregarMais = async () => {
  if (carregandoMais.value || !temMais.value) {
    return;
  }
  carregandoMais.value = true;
  try {
    pagina.value += 1;
    await loadingPage(false);
  } finally {
    carregandoMais.value = false;
  }
};

const atualizaPublicacao = (postAtualizado: PostCardItem) => {
  if (!('totalLikes' in postAtualizado)) {
    return;
  }
  const findIndex = posts.value.findIndex((e) => e.publicacao_id === postAtualizado.publicacao_id);
  if (findIndex !== -1) {
    posts.value[findIndex] = postAtualizado;
  }
};

onMounted(async () => {
  skeleton.value = true;
  try {
    await loadingPage(true);
  } finally {
    skeleton.value = false;
  }
});
</script>
