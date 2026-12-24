// Status possíveis. Espelha o enum StatusAgendamento do Java
// o "|" significa "ou": o valor só pode ser uma destas
export type StatusAgendamento = "AGENDADO" | "CONCLUIDO" | "CANCELADO";

// Espelha o AgendamentoResponse do back-end, campo por campo.
export interface Agendamento {
    id: number;
    clienteId: number;
    clienteNome: string;
    barbeiroId: number;
    barbeiroNome: string;
    servicoId: number;
    servicoNome: string;
    preco: number;
    dataHoraInicio: string; // o JSON entrega datas como texto ISO
    dataHoraFim: string;
    status: StatusAgendamento;
}

// Formato dos erros da API (espelha o ErroResposta do java)
export interface ErroApi {
    status: number;
    mensagem: string;
    campos: Record<string, string> | null; // erros por campo, quando for validação
    timestamp: string;
}