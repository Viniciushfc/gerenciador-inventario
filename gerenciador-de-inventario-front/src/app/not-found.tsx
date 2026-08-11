import { Cartao, EstadoVazio, LinkBotao } from '@/modules/shared/ui';

export default function NaoEncontrado() {
  return (
    <Cartao>
      <EstadoVazio
        titulo="Página não encontrada"
        descricao="O endereço não existe ou o registro foi removido.">
        <LinkBotao href="/" variante="primaria">Ir para a lista de compras</LinkBotao>
      </EstadoVazio>
    </Cartao>
  );
}
