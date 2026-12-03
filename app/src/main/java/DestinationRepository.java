package com.example.discovertunisia;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Small offline catalogue used by the list, detail, search, and map screens. */
final class DestinationRepository {

    private static final List<Destination> DESTINATIONS = Collections.unmodifiableList(Arrays.asList(
            new Destination(
                    "sousse_medina", "Sousse Medina", "Sousse", "Heritage",
                    "Explore the coastal medina, its winding lanes, ramparts, Great Mosque, and historic ribat.",
                    R.drawable.souse, 35.8270, 10.6369,
                    "https://whc.unesco.org/en/list/498/"),
            new Destination(
                    "carthage", "Carthage", "Tunis", "Archaeological",
                    "Visit the remains of the ancient Punic and Roman city overlooking the Gulf of Tunis.",
                    R.drawable.carthage, 36.8528, 10.3233,
                    "https://whc.unesco.org/en/list/37/"),
            new Destination(
                    "djerba_island", "Djerba Island", "Medenine", "Beach",
                    "Discover Djerba's island landscape, traditional settlements, and Mediterranean shores.",
                    R.drawable.djerba, 33.8750, 10.8570,
                    "https://whc.unesco.org/en/list/1640/"),
            new Destination(
                    "tozeur_oasis", "Tozeur Oasis", "Tozeur", "Nature",
                    "Explore the oasis landscapes and palm groves at the edge of Tunisia's desert region.",
                    R.drawable.tozeur, 33.9197, 8.1335,
                    "https://www.discovertunisia.com/en/tunisie-sahara/canyons-and-oases"),
            new Destination(
                    "great_mosque_kairouan", "Great Mosque of Kairouan", "Kairouan", "Religious",
                    "See one of Kairouan's major monuments in a city known for its historic Islamic heritage.",
                    R.drawable.kairaoun, 35.6781, 10.0963,
                    "https://whc.unesco.org/en/list/499/")
    ));

    private DestinationRepository() { }

    static List<Destination> getAll() {
        return DESTINATIONS;
    }

    static Destination findById(String id) {
        if (id == null) return null;
        for (Destination destination : DESTINATIONS) {
            if (destination.getId().equals(id)) return destination;
        }
        return null;
    }
}