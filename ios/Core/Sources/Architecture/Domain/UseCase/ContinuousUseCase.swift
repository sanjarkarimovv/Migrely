/// A use case that keeps reporting, such as a database observation.
///
/// The stream never throws: the repository catches every failure and emits it as a value (profile §7).
/// Consume it only from a task that is cancelled with the screen, through `BaseViewModel.observe`.
public protocol ContinuousUseCase<Input, Output>: Sendable {
    associatedtype Input: Sendable
    associatedtype Output: Sendable

    func execute(_ input: Input) -> AsyncStream<Output>
}
