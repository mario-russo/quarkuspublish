import { type FeedItem } from "src/components/feed/types";
import api from "../api/axiosDomain";


export const buscaFeedGlobal = async (page : number, tamanho :number): Promise<FeedItem[]> => {
  const response = await api.get<FeedItem[]>('feed/global/',{
     params: {
      pagina: page,
      tamanho: tamanho
    }
  });
  return response.data
};


