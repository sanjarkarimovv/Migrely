import ArchitectureDomain
import ArchitectureTestSupport
import Testing

private struct PlainError: Error {}

@MainActor
struct UseCaseExecutorTests {
    private let executor = UseCaseExecutor()

    @Test func deliversTheResult() async throws {
        let results = Recorder<String>()
        executor.execute(StubUseCase<Int, String> { "value \($0)" }, 7, onResult: results.record)

        try await waitUntil { results.values == ["value 7"] }
    }

    @Test func passesADomainErrorThrough() async throws {
        let errors = Recorder<any DomainError>()
        executor.execute(
            StubUseCase<Void, String> { throw StubError() },
            onResult: { _ in Issue.record("no result expected") },
            onError: errors.record
        )

        try await waitUntil { errors.values.count == 1 }
        #expect(errors.values.first is StubError)
    }

    @Test func wrapsAnyOtherErrorAsUnknown() async throws {
        let errors = Recorder<any DomainError>()
        executor.execute(
            StubUseCase<Void, String> { throw PlainError() },
            onResult: { _ in Issue.record("no result expected") },
            onError: errors.record
        )

        try await waitUntil { errors.values.count == 1 }
        let unknown = try #require(errors.values.first as? UnknownDomainError)
        #expect(unknown.underlying is PlainError)
    }

    @Test func theLatestRunWithTheSameKeyWins() async throws {
        let gate = Gate()
        let results = Recorder<String>()
        let slow = StubUseCase<Void, String> {
            await gate.wait()
            return "old"
        }
        executor.execute(slow, latestWinsKey: "today", onResult: results.record)
        executor.execute(StubUseCase<Void, String> { "new" }, latestWinsKey: "today", onResult: results.record)

        try await waitUntil { results.values == ["new"] }
        await gate.open()
        try await waitUntil { executor.activeRunCount == 0 }
        #expect(results.values == ["new"])
    }

    @Test func runsWithoutAKeyAreAllDelivered() async throws {
        let gate = Gate()
        let results = Recorder<String>()
        let slow = StubUseCase<Void, String> {
            await gate.wait()
            return "old"
        }
        executor.execute(slow, onResult: results.record)
        executor.execute(StubUseCase<Void, String> { "new" }, onResult: results.record)

        try await waitUntil { results.values == ["new"] }
        await gate.open()
        try await waitUntil { results.values == ["new", "old"] }
    }

    @Test func cancelAllDropsResultsAndErrors() async throws {
        let gate = Gate()
        let results = Recorder<String>()
        let errors = Recorder<any DomainError>()
        executor.execute(
            StubUseCase<Void, String> {
                await gate.wait()
                return "late"
            },
            onResult: results.record,
            onError: errors.record
        )
        executor.execute(
            StubUseCase<Void, String> {
                await gate.wait()
                throw StubError()
            },
            onResult: results.record,
            onError: errors.record
        )

        executor.cancelAll()
        await gate.open()
        try await waitUntil { executor.activeRunCount == 0 }
        #expect(results.values.isEmpty)
        #expect(errors.values.isEmpty)
    }

    @Test func aCancellationErrorIsNotReported() async throws {
        let errors = Recorder<any DomainError>()
        executor.execute(
            StubUseCase<Void, String> { throw CancellationError() },
            onResult: { _ in Issue.record("no result expected") },
            onError: errors.record
        )

        try await waitUntil { executor.activeRunCount == 0 }
        #expect(errors.values.isEmpty)
    }
}
