import { api } from "@/lib/api";
import { Agendamento } from "@/types/agendamento";


// Busca todos os agendamentos. Equivale a GET /agendamentos no Spring
export function listarAgendamentos(): Promise<Agendamento[]> {
    //cache: "no-store" garante dados sempre atualizados (sem reaproveitar respostas antigas)
    return api<Agendamento[]>("/agendamentos", {cache: "no-store"});
}