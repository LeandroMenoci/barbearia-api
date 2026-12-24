
// Converte "2027-01-15T14:30:00" em "15/01/2027 14:30"
export function formatarDataHora(iso: string): string {
    return new Date(iso).toLocaleString("pt-BR", {
        dateStyle: "short",
        timeStyle: "short",
    });
}

// Converse 45 em "R$ 45,00"
export function formatarPreco(valor: number): string {
    return valor.toLocaleString("pt-BR", {style: "currency", currency: "BRL"});
}