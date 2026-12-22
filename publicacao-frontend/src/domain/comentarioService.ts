import type { comentarios } from "src/components/feed/types";
import api from "./api/axiosDomain";


interface salvaComentario {

  conteudo: string;
  dataPublicacao: Date
  publicacao_id: number

}

export const salveComents = async (comentario : salvaComentario) => {
  const responsse = await api.post('/comentarios',comentario);
  return responsse
};

export const buscaComentariosPorPublicacao = async (
  publicacaoId: number,
  pagina = 0,
  tamanho = 10,
): Promise<comentarios[]> => {
  const response = await api.get<comentarios[]>(`/comentarios/publicacao/${publicacaoId}`, {
    params: {
      pagina,
      tamanho,
    },
  });
  return response.data;
};
