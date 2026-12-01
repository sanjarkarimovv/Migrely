/// Thrown by `waitUntil` when its condition does not hold in time.
public enum WaitError: Error {
    case timedOut
}

/// Waits until `condition` holds, for at most `timeout`. Throws `WaitError.timedOut` otherwise.
@MainActor
public func waitUntil(
    timeout: Duration = .seconds(2),
    _ condition: @MainActor () -> Bool
) async throws {
    let clock = ContinuousClock()
    let deadline = clock.now.advanced(by: timeout)
    while !condition() {
        guard clock.now < deadline else { throw WaitError.timedOut }
        try await Task.sleep(for: .milliseconds(1))
    }
}
