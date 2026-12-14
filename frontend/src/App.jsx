import React, { useMemo, useState } from "react";

const CLIENTES_INICIAIS = [
  { id: 1, nome: "João Silva", endereco: "Rua das Flores, 123 - São Paulo/SP" },
  { id: 2, nome: "Maria Santos", endereco: "Av. Paulista, 456 - São Paulo/SP" },
  { id: 3, nome: "Pedro Oliveira", endereco: "Rua Copacabana, 789 - Rio/RJ" },
];

const RESTAURANTES_INICIAIS = [
  {
    id: 1,
    nome: "Pizza Palace",
    categoria: "Pizzaria",
    itens: [
      { id: 101, nome: "Pizza Calabresa", descricao: "Mussarela, calabresa fatiada, cebola e orégano", preco: 54.9 },
      { id: 102, nome: "Pizza Margherita", descricao: "Molho de tomate, mussarela fresca, manjericão e azeite", preco: 49.9 },
      { id: 103, nome: "Refrigerante Lata 350ml", descricao: "Coca-Cola, Guaraná ou Zero bem gelados", preco: 7.5 },
    ],
  },
  {
    id: 2,
    nome: "Burger House",
    categoria: "Hamburgueria",
    itens: [
      { id: 201, nome: "Classic Smash Duplo", descricao: "Dois blends 90g, cheddar, picles e molho da casa", preco: 38.0 },
      { id: 202, nome: "Batata Rústica", descricao: "Porção individual com alecrim e maionese defumada", preco: 16.5 },
      { id: 203, nome: "Milkshake Baunilha", descricao: "Cremoso 400ml com calda artesanal", preco: 21.0 },
    ],
  },
  {
    id: 3,
    nome: "Sushi Master",
    categoria: "Japonesa",
    itens: [
      { id: 301, nome: "Combo Salmão 16 peças", descricao: "Sashimi, niguiri e hot rolls crocantes", preco: 78.0 },
      { id: 302, nome: "Yakisoba Tradicional", descricao: "Macarrão oriental, legumes selecionados e shoyu", preco: 46.0 },
    ],
  },
];

const ETAPAS = ["Escolhendo", "Revisando Comanda", "Pagamento", "Pedido Enviado"];

const formatBRL = (valor) =>
  valor.toLocaleString("pt-BR", { style: "currency", currency: "BRL" });

export default function App() {
  const [clientes, setClientes] = useState(CLIENTES_INICIAIS);
  const [clienteId, setClienteId] = useState(1);
  const [restauranteId, setRestauranteId] = useState(1);
  const [etapaIdx, setEtapaIdx] = useState(0);
  const [comanda, setComanda] = useState([]);
  const [inputMsg, setInputMsg] = useState("");
  const [formaPagamento, setFormaPagamento] = useState("PIX");
  const [pedidoConfirmado, setPedidoConfirmado] = useState(null);

  const [mostrarCadastroCliente, setMostrarCadastroCliente] = useState(false);
  const [novoNomeCliente, setNovoNomeCliente] = useState("");
  const [novoEnderecoCliente, setNovoEnderecoCliente] = useState("");

  const clienteAtual = useMemo(
    () => clientes.find((c) => c.id === Number(clienteId)) || clientes[0],
    [clientes, clienteId]
  );

  const restauranteAtual = useMemo(
    () => RESTAURANTES_INICIAIS.find((r) => r.id === Number(restauranteId)) || RESTAURANTES_INICIAIS[0],
    [restauranteId]
  );

  const [mensagens, setMensagens] = useState([
    {
      id: 1,
      autor: "garcom",
      texto: `Olá, ${CLIENTES_INICIAIS[0].nome}! Bem-vindo ao ${RESTAURANTES_INICIAIS[0].nome}. Dê uma olhada no cardápio ao lado e me diga o que você quer pedir hoje — eu anoto tudo aqui na sua comanda!`,
    },
  ]);

  const totalComanda = useMemo(
    () => comanda.reduce((acc, item) => acc + item.preco * item.qtd, 0),
    [comanda]
  );

  const handleCadastrarCliente = (e) => {
    e.preventDefault();
    const nomeLimpo = novoNomeCliente.trim();
    const enderecoLimpo = novoEnderecoCliente.trim();
    if (!nomeLimpo || !enderecoLimpo) return;

    const novoCliente = {
      id: Date.now(),
      nome: nomeLimpo,
      endereco: enderecoLimpo,
    };

    setClientes((prev) => [...prev, novoCliente]);
    setClienteId(novoCliente.id);
    setNovoNomeCliente("");
    setNovoEnderecoCliente("");
    setMostrarCadastroCliente(false);
    setMensagens((prev) => [
      ...prev,
      {
        id: Date.now() + 1,
        autor: "garcom",
        texto: `Cadastro concluído, ${novoCliente.nome}! Vou entregar em ${novoCliente.endereco}. O que vamos pedir hoje?`,
      },
    ]);
  };

  const adicionarItemNaComanda = (item, viaChat = true) => {
    setPedidoConfirmado(null);
    setComanda((prev) => {
      const existente = prev.find((i) => i.id === item.id);
      if (existente) {
        return prev.map((i) => (i.id === item.id ? { ...i, qtd: i.qtd + 1 } : i));
      }
      return [...prev, { ...item, qtd: 1 }];
    });

    if (viaChat) {
      setEtapaIdx(0);
      setMensagens((prev) => [
        ...prev,
        { id: Date.now() + Math.random(), autor: "cliente", texto: `Quero adicionar: ${item.nome}` },
        {
          id: Date.now() + Math.random() + 1,
          autor: "garcom",
          texto: `Anotado! Coloquei ${item.nome} (${formatBRL(item.preco)}) na comanda. Vai querer mais alguma coisa ou já podemos fechar o pedido?`,
        },
      ]);
    }
  };

  const responderGarcom = (textoUsuario) => {
    const limpo = textoUsuario.trim();
    if (!limpo) return;

    const msgCliente = { id: Date.now(), autor: "cliente", texto: limpo };
    const textoLower = limpo.toLowerCase();

    const itemMencionado = restauranteAtual.itens.find(
      (item) =>
        textoLower.includes(item.nome.toLowerCase().split(" ")[0]) ||
        textoLower.includes(item.nome.toLowerCase())
    );

    let respostaGarcom = "";
    let proximaEtapa = etapaIdx;

    if (itemMencionado) {
      adicionarItemNaComanda(itemMencionado, false);
      proximaEtapa = 0;
      respostaGarcom = `Perfeito, anotei ${itemMencionado.nome} na sua comanda! Posso te sugerir uma bebida ou acompanhamento antes de fecharmos?`;
    } else if (
      textoLower.includes("fechar") ||
      textoLower.includes("pagar") ||
      textoLower.includes("pagamento") ||
      textoLower.includes("só isso") ||
      textoLower.includes("so isso")
    ) {
      if (comanda.length === 0) {
        respostaGarcom = "Ainda não tem nenhum item anotado na comanda! Escolha algo no cardápio ou me diga o que deseja.";
      } else {
        proximaEtapa = 1;
        respostaGarcom = `Certo! Revise sua comanda (${formatBRL(totalComanda)}). A entrega será em ${clienteAtual.endereco}. Se estiver tudo ok, clique em Seguir para Pagamento ou me diga que confirma!`;
      }
    } else if (textoLower.includes("confirm") || textoLower.includes("pode mandar")) {
      if (comanda.length === 0) {
        respostaGarcom = "Vamos escolher pelo menos um item primeiro para eu montar o pedido.";
      } else {
        proximaEtapa = 2;
        respostaGarcom = `Comanda confirmada! Vou te direcionar para o pagamento via ${formaPagamento}. Assim que concluir, o pedido já vai para a cozinha.`;
      }
    } else {
      respostaGarcom = `No ${restauranteAtual.nome} temos opções excelentes como ${restauranteAtual.itens
        .slice(0, 2)
        .map((i) => `${i.nome} (${formatBRL(i.preco)})`)
        .join(" e ")}. O que vai sair hoje?`;
    }

    setEtapaIdx(proximaEtapa);
    setMensagens((prev) => [
      ...prev,
      msgCliente,
      { id: Date.now() + 2, autor: "garcom", texto: respostaGarcom },
    ]);
    setInputMsg("");
  };

  const handleSubmitChat = (e) => {
    e.preventDefault();
    responderGarcom(inputMsg);
  };

  const handleTrocarRestaurante = (novoId) => {
    const idNum = Number(novoId);
    setRestauranteId(idNum);
    setComanda([]);
    setEtapaIdx(0);
    setPedidoConfirmado(null);
    const novoRest = RESTAURANTES_INICIAIS.find((r) => r.id === idNum);
    setMensagens((prev) => [
      ...prev,
      {
        id: Date.now(),
        autor: "garcom",
        texto: `Mudamos para o ${novoRest.nome} (${novoRest.categoria}). Comecei uma comanda nova para você — o que vamos pedir aqui?`,
      },
    ]);
  };

  const handleConcluirPagamento = () => {
    const numeroPedido = Math.floor(1000 + Math.random() * 9000);
    setPedidoConfirmado({
      numero: numeroPedido,
      restaurante: restauranteAtual.nome,
      cliente: clienteAtual.nome,
      endereco: clienteAtual.endereco,
      total: totalComanda,
      pagamento: formaPagamento,
      status: "CONFIRMADO",
    });
    setEtapaIdx(3);
    setMensagens((prev) => [
      ...prev,
      {
        id: Date.now(),
        autor: "garcom",
        texto: `Pagamento via ${formaPagamento} aprovado! Seu pedido #${numeroPedido} no ${restauranteAtual.nome} já está CONFIRMADO e será entregue em ${clienteAtual.endereco}.`,
      },
    ]);
    setComanda([]);
  };

  return (
    <div className="min-h-screen bg-[#FAF8F5] text-[#1F2937] flex flex-col">
      <header className="bg-white border-b border-[#E5E7EB] px-6 py-4 flex flex-wrap items-center justify-between gap-4">
        <div>
          <span className="text-xs font-semibold uppercase tracking-wider text-[#D94E34]">
            Atendimento Guiado por IA
          </span>
          <h1 className="text-xl font-bold text-[#1E3A2F]">
            Bistrô Delivery • Garçom Digital
          </h1>
        </div>

        <div className="flex flex-wrap items-center gap-3">
          <label className="text-sm flex items-center gap-2">
            <span className="font-medium text-[#4B5563]">Cliente:</span>
            <select
              value={clienteAtual.id}
              onChange={(e) => setClienteId(Number(e.target.value))}
              className="border border-[#D1D5DB] rounded-lg px-3 py-1.5 bg-[#FAF8F5] text-sm"
            >
              {clientes.map((c) => (
                <option key={c.id} value={c.id}>
                  {c.nome}
                </option>
              ))}
            </select>
          </label>

          <button
            type="button"
            onClick={() => setMostrarCadastroCliente((prev) => !prev)}
            className="px-3 py-1.5 rounded-lg bg-[#1E3A2F] hover:bg-[#152921] text-white text-xs font-semibold cursor-pointer"
          >
            {mostrarCadastroCliente ? "Fechar cadastro" : "+ Cadastrar cliente"}
          </button>

          <label className="text-sm flex items-center gap-2">
            <span className="font-medium text-[#4B5563]">Restaurante:</span>
            <select
              value={restauranteId}
              onChange={(e) => handleTrocarRestaurante(e.target.value)}
              className="border border-[#D1D5DB] rounded-lg px-3 py-1.5 bg-[#FAF8F5] text-sm"
            >
              {RESTAURANTES_INICIAIS.map((r) => (
                <option key={r.id} value={r.id}>
                  {r.nome} ({r.categoria})
                </option>
              ))}
            </select>
          </label>
        </div>
      </header>

      {mostrarCadastroCliente && (
        <div className="bg-[#FFFEFC] border-b border-[#E5E7EB] px-6 py-4">
          <form
            onSubmit={handleCadastrarCliente}
            className="max-w-7xl mx-auto flex flex-wrap items-end gap-3"
          >
            <div className="flex-1 min-w-[200px]">
              <label className="block text-xs font-semibold text-[#374151] mb-1">
                Nome completo
              </label>
              <input
                type="text"
                required
                value={novoNomeCliente}
                onChange={(e) => setNovoNomeCliente(e.target.value)}
                placeholder="Ex.: Lucas Almeida"
                className="w-full border border-[#D1D5DB] rounded-xl px-3 py-2 text-sm bg-white focus:outline-none focus:border-[#D94E34]"
              />
            </div>

            <div className="flex-[2] min-w-[260px]">
              <label className="block text-xs font-semibold text-[#374151] mb-1">
                Endereço de entrega
              </label>
              <input
                type="text"
                required
                value={novoEnderecoCliente}
                onChange={(e) => setNovoEnderecoCliente(e.target.value)}
                placeholder="Ex.: Rua Augusta, 500 - São Paulo/SP"
                className="w-full border border-[#D1D5DB] rounded-xl px-3 py-2 text-sm bg-white focus:outline-none focus:border-[#D94E34]"
              />
            </div>

            <button
              type="submit"
              className="px-4 py-2 rounded-xl bg-[#D94E34] hover:bg-[#BE3E26] text-white text-sm font-semibold cursor-pointer"
            >
              Salvar e selecionar
            </button>
          </form>
        </div>
      )}

      <main className="flex-1 max-w-7xl w-full mx-auto p-6 grid grid-cols-1 lg:grid-cols-12 gap-6">
        <section className="lg:col-span-7 space-y-4">
          <div className="bg-white rounded-2xl p-5 border border-[#E5E7EB] shadow-sm">
            <div className="flex items-center justify-between border-b border-[#F3F4F6] pb-3 mb-4">
              <div>
                <h2 className="text-lg font-bold text-[#1E3A2F]">
                  Cardápio — {restauranteAtual.nome}
                </h2>
                <p className="text-xs text-[#6B7280]">
                  Entrega em: {clienteAtual.endereco}
                </p>
              </div>
              <span className="text-xs font-medium px-3 py-1 rounded-full bg-[#FEF2F2] text-[#D94E34]">
                {restauranteAtual.categoria}
              </span>
            </div>

            <div className="space-y-3">
              {restauranteAtual.itens.map((item) => (
                <div
                  key={item.id}
                  className="flex items-center justify-between gap-4 p-4 rounded-xl border border-[#F3F4F6] hover:border-[#D94E34]/40 transition bg-[#FFFEFC]"
                >
                  <div>
                    <h3 className="font-semibold text-[#111827]">{item.nome}</h3>
                    <p className="text-sm text-[#6B7280]">{item.descricao}</p>
                    <p className="text-sm font-bold text-[#2E6F40] mt-1">
                      {formatBRL(item.preco)}
                    </p>
                  </div>
                  <button
                    type="button"
                    onClick={() => adicionarItemNaComanda(item, true)}
                    className="shrink-0 px-4 py-2 rounded-xl bg-[#D94E34] hover:bg-[#BE3E26] text-white text-sm font-medium cursor-pointer"
                  >
                    Pedir ao garçom
                  </button>
                </div>
              ))}
            </div>
          </div>
        </section>

        <section className="lg:col-span-5 flex flex-col gap-5">
          <div className="bg-white rounded-2xl border border-[#E5E7EB] shadow-sm flex flex-col h-[420px]">
            <div className="px-4 py-3 border-b border-[#F3F4F6] flex items-center justify-between">
              <span className="font-bold text-sm text-[#1E3A2F]">
                Garçom Virtual
              </span>
              <span className="text-xs font-medium text-[#D94E34]">
                Etapa: {ETAPAS[etapaIdx]}
              </span>
            </div>

            <div className="flex-1 overflow-y-auto p-4 space-y-3">
              {mensagens.map((m) => (
                <div
                  key={m.id}
                  className={`max-w-[85%] rounded-2xl px-4 py-2.5 text-sm leading-relaxed ${
                    m.autor === "garcom"
                      ? "bg-[#F3F4F6] text-[#1F2937] self-start"
                      : "bg-[#1E3A2F] text-white ml-auto"
                  }`}
                >
                  {m.texto.replace(/\*\*/g, "")}
                </div>
              ))}
            </div>

            <div className="px-4 py-2 flex flex-wrap gap-2 border-t border-[#F9FAFB]">
              {["Ver opções do cardápio", "Só isso, pode fechar", "Confirmar pedido"].map(
                (chip) => (
                  <button
                    key={chip}
                    type="button"
                    onClick={() => responderGarcom(chip)}
                    className="text-xs px-3 py-1 rounded-full bg-[#FAF8F5] hover:bg-[#F3F4F6] border border-[#E5E7EB] text-[#374151] cursor-pointer"
                  >
                    {chip}
                  </button>
                )
              )}
            </div>

            <form onSubmit={handleSubmitChat} className="p-3 border-t border-[#F3F4F6] flex gap-2">
              <input
                type="text"
                value={inputMsg}
                onChange={(e) => setInputMsg(e.target.value)}
                placeholder="Ex.: Quero uma pizza calabresa e fechar..."
                className="flex-1 border border-[#D1D5DB] rounded-xl px-3 py-2 text-sm focus:outline-none focus:border-[#D94E34]"
              />
              <button
                type="submit"
                className="px-4 py-2 rounded-xl bg-[#1E3A2F] hover:bg-[#152921] text-white text-sm font-medium cursor-pointer"
              >
                Enviar
              </button>
            </form>
          </div>

          <div className="bg-white rounded-2xl p-5 border border-[#E5E7EB] shadow-sm space-y-4">
            <div className="flex items-center justify-between">
              <h2 className="font-bold text-[#1E3A2F]">Comanda Anotada</h2>
              <span className="text-sm font-bold text-[#2E6F40]">
                {formatBRL(totalComanda)}
              </span>
            </div>

            {comanda.length === 0 ? (
              <p className="text-sm text-[#6B7280]">
                Nenhum item na comanda ainda. Peça pelo chat ou clique em “Pedir ao garçom”.
              </p>
            ) : (
              <ul className="divide-y divide-[#F3F4F6] text-sm">
                {comanda.map((item) => (
                  <li key={item.id} className="py-2 flex justify-between">
                    <span>
                      {item.qtd}x {item.nome}
                    </span>
                    <span className="font-medium">
                      {formatBRL(item.preco * item.qtd)}
                    </span>
                  </li>
                ))}
              </ul>
            )}

            {comanda.length > 0 && etapaIdx < 2 && (
              <button
                type="button"
                onClick={() => setEtapaIdx(2)}
                className="w-full py-2.5 rounded-xl bg-[#2E6F40] hover:bg-[#235632] text-white text-sm font-semibold cursor-pointer"
              >
                Seguir para Pagamento ({formatBRL(totalComanda)})
              </button>
            )}

            {etapaIdx === 2 && comanda.length > 0 && (
              <div className="pt-3 border-t border-[#E5E7EB] space-y-3">
                <p className="text-sm font-semibold text-[#1E3A2F]">
                  Escolha a forma de pagamento:
                </p>
                <div className="grid grid-cols-3 gap-2">
                  {["PIX", "CARTAO", "DINHEIRO"].map((metodo) => (
                    <button
                      key={metodo}
                      type="button"
                      onClick={() => setFormaPagamento(metodo)}
                      className={`py-2 rounded-xl text-xs font-semibold border cursor-pointer ${
                        formaPagamento === metodo
                          ? "bg-[#1E3A2F] text-white border-[#1E3A2F]"
                          : "bg-[#FAF8F5] text-[#374151] border-[#D1D5DB]"
                      }`}
                    >
                      {metodo}
                    </button>
                  ))}
                </div>
                <button
                  type="button"
                  onClick={handleConcluirPagamento}
                  className="w-full py-2.5 rounded-xl bg-[#D94E34] hover:bg-[#BE3E26] text-white text-sm font-semibold cursor-pointer"
                >
                  Confirmar Pagamento e Enviar Pedido
                </button>
              </div>
            )}

            {pedidoConfirmado && (
              <div className="p-3.5 rounded-xl bg-[#ECFDF5] border border-[#A7F3D0] text-sm text-[#065F46] space-y-1">
                <p className="font-bold">
                  Pedido #{pedidoConfirmado.numero} — {pedidoConfirmado.status}
                </p>
                <p>
                  {pedidoConfirmado.restaurante} • {formatBRL(pedidoConfirmado.total)} ({pedidoConfirmado.pagamento})
                </p>
                <p className="text-xs">Destino: {pedidoConfirmado.endereco}</p>
              </div>
            )}
          </div>
        </section>
      </main>
    </div>
  );
}