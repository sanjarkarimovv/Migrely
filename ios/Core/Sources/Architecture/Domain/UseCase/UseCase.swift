/// One user action, as on Android: one use case, one single-function repository protocol.
///
/// `execute` is a nonisolated `async` function, so it runs off the main actor. Expected failures are
/// values inside `Output` (an enum); only unexpected ones are thrown, as a `DomainError`.
public protocol UseCase<Input, Output>: Sendable {
    associatedtype Input: Sendable
    associatedtype Output: Sendable

    func execute(_ input: Input) async throws -> Output
}
