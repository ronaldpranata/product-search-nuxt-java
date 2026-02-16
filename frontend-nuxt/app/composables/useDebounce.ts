export const useDebounce = () => {
  let timeoutId: NodeJS.Timeout | null = null

  const debounce = (callback: () => void, delay: number = 300): void => {
    if (timeoutId) {
      clearTimeout(timeoutId)
    }

    timeoutId = setTimeout(() => {
      callback()
    }, delay)
  }

  const cancel = (): void => {
    if (timeoutId) {
      clearTimeout(timeoutId)
      timeoutId = null
    }
  }

  return {
    debounce,
    cancel
  }
}
