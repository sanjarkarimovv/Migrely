import ArchitecturePresentation
import ArchitectureTestSupport
import Testing

@MainActor
struct EventChannelTests {
    private let channel = EventChannel<String>()

    @Test func deliversTwoIdenticalEventsInARow() async {
        let stream = channel.subscribe()
        channel.send("saved")
        channel.send("saved")

        var iterator = stream.makeAsyncIterator()
        #expect(await iterator.next() == "saved")
        #expect(await iterator.next() == "saved")
    }

    @Test func dropsEventsSentWhileNobodyListens() async {
        channel.send("lost")
        let stream = channel.subscribe()
        channel.send("kept")

        var iterator = stream.makeAsyncIterator()
        #expect(await iterator.next() == "kept")
    }

    @Test func deliversToEverySubscriber() async {
        let first = channel.subscribe()
        let second = channel.subscribe()
        channel.send("event")

        var firstIterator = first.makeAsyncIterator()
        var secondIterator = second.makeAsyncIterator()
        #expect(await firstIterator.next() == "event")
        #expect(await secondIterator.next() == "event")
    }

    @Test func aScreenCanListenAgainAfterItsTaskEnds() async throws {
        let firstListener = Task { @MainActor in
            for await _ in channel.subscribe() {}
        }
        try await waitUntil { channel.subscriberCount == 1 }
        firstListener.cancel()
        try await waitUntil { channel.subscriberCount == 0 }

        let stream = channel.subscribe()
        channel.send("again")
        var iterator = stream.makeAsyncIterator()
        #expect(await iterator.next() == "again")
    }
}
