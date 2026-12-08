import Foundation

struct FavoritePlace: Decodable, Identifiable {
    let place: Place
    var note: String?
    var id: String { place.id }

    init(place: Place, note: String? = nil) {
        self.place = place
        self.note = note
    }

    init(from decoder: Decoder) throws {
        place = try Place(from: decoder)
        let container = try decoder.container(keyedBy: CodingKeys.self)
        note = try container.decodeIfPresent(String.self, forKey: .note)
    }

    private enum CodingKeys: String, CodingKey {
        case note
    }
}
