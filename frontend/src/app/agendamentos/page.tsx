"use client";
import AgendamentoCard from "@/components/AgendamentoCard";
import { listarAgendamentos } from "@/services/agendamentoService";
import { Agendamento } from "@/types/agendamento";
import { useEffect, useState } from "react";

 // roda no navegador: necessário para usar o useState e useEffect

export default function AgendamentosPage() {
    // useState guarda dados que, ao mudarem, fazem a tela ser redesenhada
    const [agendamentos, setAgendamentos] = useState<Agendamento[]>([]);
    const [carregando, setCarregando] = useState(true);
    const [erro, setErro] = useState<string | null>(null);

    // useEffect com [] no final = executa UMA vez, quando a página aparece
    useEffect(() => {
        listarAgendamentos()
            .then(setAgendamentos)                         // sucesso: guarda a lista
            .catch((e: Error) => setErro(e.message))       // falha: guarda a mensagem
            .finally(() => setCarregando(false));          // em ambos os casos, para de "carregar"
    }, []);

    // Renderização condicional: cada estado mostra algo diferente
    if (carregando) return <p className="p-8">Carregando...</p>;
    if (erro) return <p className="p-8 text-red-600">Erro: {erro}</p>

    return (
        <main className="mx-auto max-w-2x1 p-8">
            <h1 className="mb-6 text-2x1 font-bold">Agendamentos</h1>

            {agendamentos.length === 0 ? (
                <p className="text-gray-500">Nenhum agendamento por enquanto.</p>
            ) : (
                <ul className="space-y-3">
                    {/*key ajuda o React a identificar cada item da lita */}
                    {agendamentos.map((a) => (
                        <AgendamentoCard key={a.id} agendamento={a}/>
                    ))}
                </ul>
            )}
        </main>
    );
}

