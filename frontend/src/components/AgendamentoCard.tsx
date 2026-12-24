import { formatarDataHora, formatarPreco } from "@/lib/formatadores";
import { Agendamento } from "@/types/agendamento";

// Cor do "selo" de acordo com o status. Record<chave, valor> = dicionário tipado
const coresStatus: Record<Agendamento["status"], string> = {
    AGENDADO: "bg-blue-100 text-blue-800",
    CONCLUIDO: "bg-green-100 text-green-800",
    CANCELADO: "bg-red-100 text-red-800"
};

// "props" são os dados que o componente pai entrega. Aqui, um agendamento
interface Props {
    agendamento: Agendamento;
}

export default function AgendamentoCard({agendamento}: Props) {
    return (
        <li className="rounded-lg border border-gray-200 p-4 shadow-sm">
            <div className="flex items-center justify-between">
                <h2 className="font-semibold">{agendamento.clienteNome}</h2>
                <span className={`rounded-full px-3 py-1 text-xs font-medium ${coresStatus[agendamento.status]}`}>
                    {agendamento.status}
                </span>
            </div>

            <p className="mt-2 text-sm text-gray-600">
                {agendamento.servicoNome} com { agendamento.barbeiroNome}
            </p>
            <p className="text-sm text-gray-600">
                {formatarDataHora(agendamento.dataHoraInicio)} - {formatarPreco(agendamento.preco)}
            </p>
        </li>
    );
}