/// The one function `GetTodayUseCase` needs.
public protocol GetNowRepository: Sendable {
    func now() async throws -> NowDomainModel
}
