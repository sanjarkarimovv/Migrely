import Foundation

/// Runs one-shot use cases for a view model and delivers their results on the main actor.
///
/// - A result or error of a cancelled run is dropped, never delivered.
/// - Runs that share a `latestWinsKey` replace each other: starting one cancels the previous one, so an
///   older, slower read can never overwrite a newer one (Android issue: unordered async reads, an S2).
/// - A `CancellationError` is not an error: it is dropped too.
@MainActor
public final class UseCaseExecutor {
    private var runs: [UUID: Task<Void, Never>] = [:]
    private var latestRunByKey: [String: UUID] = [:]

    public init() {}

    /// How many runs are still in flight. For tests.
    public var activeRunCount: Int { runs.count }

    public func execute<Action: UseCase>(
        _ useCase: Action,
        _ input: Action.Input,
        latestWinsKey: String? = nil,
        onResult: @escaping @MainActor (Action.Output) -> Void,
        onError: @escaping @MainActor (any DomainError) -> Void = { _ in }
    ) {
        let id = UUID()
        if let latestWinsKey {
            if let previous = latestRunByKey[latestWinsKey] {
                runs[previous]?.cancel()
            }
            latestRunByKey[latestWinsKey] = id
        }
        runs[id] = Task { [weak self] in
            defer { self?.finish(id, latestWinsKey: latestWinsKey) }
            do {
                let output = try await useCase.execute(input)
                guard !Task.isCancelled else { return }
                onResult(output)
            } catch is CancellationError {
                return
            } catch {
                guard !Task.isCancelled else { return }
                onError((error as? any DomainError) ?? UnknownDomainError(underlying: error))
            }
        }
    }

    public func execute<Action: UseCase>(
        _ useCase: Action,
        latestWinsKey: String? = nil,
        onResult: @escaping @MainActor (Action.Output) -> Void,
        onError: @escaping @MainActor (any DomainError) -> Void = { _ in }
    ) where Action.Input == Void {
        execute(useCase, (), latestWinsKey: latestWinsKey, onResult: onResult, onError: onError)
    }

    /// Cancels every run in flight. Their results are dropped.
    public func cancelAll() {
        for run in runs.values {
            run.cancel()
        }
    }

    private func finish(_ id: UUID, latestWinsKey: String?) {
        runs[id] = nil
        if let latestWinsKey, latestRunByKey[latestWinsKey] == id {
            latestRunByKey[latestWinsKey] = nil
        }
    }
}
