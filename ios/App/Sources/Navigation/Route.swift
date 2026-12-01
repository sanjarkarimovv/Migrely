/// Every screen the stack can push. Home is the root and is not a route. Cases are added as features are
/// ported; a saved path with an unknown case restores to the root (Router). Cases carry ids, never models.
enum Route: Hashable, Sendable {}

/// Swift cannot synthesize Codable for an enum without cases. Delete this extension with the first case and let
/// the compiler synthesize it.
extension Route: Codable {
    init(from decoder: any Decoder) throws {
        throw DecodingError.dataCorrupted(
            DecodingError.Context(codingPath: decoder.codingPath, debugDescription: "Migrely has no routes yet")
        )
    }

    func encode(to encoder: any Encoder) throws {
        switch self {}
    }
}
