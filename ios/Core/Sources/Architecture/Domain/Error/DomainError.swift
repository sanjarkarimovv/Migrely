/// An unexpected failure that reached the domain. Expected failures are values, never errors.
public protocol DomainError: Error {}

/// Anything thrown that is not a `DomainError`, wrapped by `UseCaseExecutor`.
public struct UnknownDomainError: DomainError {
    public let underlying: any Error

    public init(underlying: any Error) {
        self.underlying = underlying
    }
}
