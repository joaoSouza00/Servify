/** RN17: média com uma casa decimal; sem avaliações, o prestador aparece como "Novo". */
export function ratingLabel(average: number, count: number): string {
  if (count === 0) return 'Novo'
  return average.toLocaleString('pt-BR', { minimumFractionDigits: 1, maximumFractionDigits: 1 })
}

export function reviewCountLabel(count: number): string {
  return `${count} ${count === 1 ? 'avaliação' : 'avaliações'}`
}
