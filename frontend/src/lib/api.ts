import { ErroApi } from "@/types/agendamento";


// Lê o endereço da API da variável de ambiente
const API_URL = process.env.NEXT_PUBLIC_API_URL;

// Erro próprio, que carrega os detalhes devolvidos pela API (status, mensagem, campos).
export class ApiError extends Error {
    constructor(
        public status: number,
        message: string,
        public campos: Record<string, string> | null = null
    ) {
        super(message);
    }
}

// Função genérica: <T> é o tipo de dado que esperamos receber (ex.: Agendamento[])
export async function api<T>(caminho: string, opcoes?: RequestInit): Promise<T> {
    let resposta: Response;

    try {
        resposta = await fetch(`${API_URL}${caminho}`, {
            ...opcoes,
            headers: {"Content-Type": "application/json", ...opcoes?.headers},
        });
    } catch {
        // fetch só "lança" erro quando nem chegou na API (servidor fora do ar, CORS, sem internet)
        throw new ApiError(0, "Não foi possível conectar ao servidor");
    }

    // A api respondeu, mas com erro (400, 404, 409, 422...)
    // Usamos o formato padrão ErroResposta que criamos no back-end
    if (!resposta.ok) {
        const erro: ErroApi | null = await resposta.json().catch(() => null);
        throw new ApiError(
            resposta.status,
            erro?.mensagem ?? "Erro inesperado",
            erro?.campos ?? null
        );
    }

    // 204 No Content (ex DELETE) não tem corpo para converter em JSON
    if (resposta.status === 204) {
        return undefined as T;
    }

    return resposta.json() as Promise<T>;
}