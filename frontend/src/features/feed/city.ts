const STORAGE_KEY = 'servify:cidade'

// Com o armazenamento bloqueado (aba privada, por exemplo), a escolha só não é lembrada.
export function loadCity(): string | null {
  try {
    return localStorage.getItem(STORAGE_KEY)
  } catch {
    return null
  }
}

export function saveCity(city: string | null) {
  try {
    if (city) localStorage.setItem(STORAGE_KEY, city)
    else localStorage.removeItem(STORAGE_KEY)
  } catch {
    return
  }
}

/** A cidade lembrada pode ter ficado sem publicações desde a última visita. */
export function availableCity(city: string | null, cities: string[]): string | null {
  return city !== null && cities.includes(city) ? city : null
}
