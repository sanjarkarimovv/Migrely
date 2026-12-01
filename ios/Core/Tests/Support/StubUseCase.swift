import ArchitectureDomain

public struct StubUseCase<Input: Sendable, Output: Sendable>: UseCase {
    private let body: @Sendable (Input) async throws -> Output

    public init(_ body: @escaping @Sendable (Input) async throws -> Output) {
        self.body = body
    }

    public func execute(_ input: Input) async throws -> Output {
        try await body(input)
    }
}
