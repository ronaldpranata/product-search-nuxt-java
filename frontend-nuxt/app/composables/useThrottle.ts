/**
 * Throttle Composable
 * 
 * Throttle ensures a function is called at most once in a specified time period.
 * Unlike debounce (which delays execution), throttle executes immediately 
 * and then prevents subsequent calls for the specified duration.
 * 
 * Use Cases:
 * - Scroll events
 * - Resize events
 * - Button clicks (prevent spam)
 * - API rate limiting
 * - Mouse move tracking
 */

export const useThrottle = () => {
  let lastCallTime = 0
  let timeoutId: NodeJS.Timeout | null = null

  /**
   * Throttle function - executes immediately, then blocks for delay period
   * 
   * @param callback - Function to execute
   * @param delay - Minimum time between executions (in milliseconds)
   * @param options - Configuration options
   */
  const throttle = (
    callback: () => void, 
    delay: number = 300,
    options: { leading?: boolean; trailing?: boolean } = { leading: true, trailing: false }
  ): void => {
    const now = Date.now()
    const timeSinceLastCall = now - lastCallTime

    // Leading edge execution
    if (options.leading && timeSinceLastCall >= delay) {
      lastCallTime = now
      callback()
    }

    // Trailing edge execution
    if (options.trailing) {
      if (timeoutId) {
        clearTimeout(timeoutId)
      }

      timeoutId = setTimeout(() => {
        if (Date.now() - lastCallTime >= delay) {
          lastCallTime = Date.now()
          callback()
        }
      }, delay - timeSinceLastCall)
    }
  }

  /**
   * Cancel any pending throttled execution
   */
  const cancel = (): void => {
    if (timeoutId) {
      clearTimeout(timeoutId)
      timeoutId = null
    }
    lastCallTime = 0
  }

  /**
   * Reset the throttle timer
   */
  const reset = (): void => {
    lastCallTime = 0
  }

  return {
    throttle,
    cancel,
    reset
  }
}
