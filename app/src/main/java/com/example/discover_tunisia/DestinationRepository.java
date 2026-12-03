package com.example.discover_tunisia;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class DestinationRepository {
    private static final List<Destination> DESTINATIONS = Collections.unmodifiableList(Arrays.asList(
            new Destination(
                    "sousse_medina", "Sousse Medina", "Sousse", "Heritage",
                    "Explore the coastal medina, its winding lanes, ramparts, Great Mosque, and historic ribat.",
                    R.drawable.destination_placeholder, 35.8270, 10.6369,
                    "https://whc.unesco.org/en/list/498/"),
            new Destination(
                    "carthage", "Carthage", "Tunis", "Archaeological",
                    "Visit the remains of the ancient Punic and Roman city overlooking the Gulf of Tunis.",
                    R.drawable.destination_placeholder, 36.8528, 10.3233,
                    "https://whc.unesco.org/en/list/37/"),
            new Destination(
                    "djerba_island", "Djerba Island", "Medenine", "Beach",
                    "Discover Djerba's island landscape, traditional settlements, and Mediterranean shores.",
                    R.drawable.destination_placeholder, 33.8750, 10.8570,
                    "https://whc.unesco.org/en/list/1640/"),
            new Destination(
                    "tozeur_oasis", "Tozeur Oasis", "Tozeur", "Nature",
                    "Explore the oasis landscapes and palm groves at the edge of Tunisia's desert region.",
                    R.drawable.destination_placeholder, 33.9197, 8.1335,
                    "https://www.discovertunisia.com/en/tunisie-sahara/canyons-and-oases"),
            new Destination(
                    "great_mosque_kairouan", "Great Mosque of Kairouan", "Kairouan", "Religious",
                    "See one of Kairouan's major monuments in a city known for its historic Islamic heritage.",
                    R.drawable.destination_placeholder, 35.6781, 10.0963,
                    "https://whc.unesco.org/en/list/499/"),
            new Destination(
                    "mahdia_medina", "Mahdia Medina", "Mahdia", "Heritage & crafts",
                    "Walk through the old medina and discover the city's silk weaving tradition and coastal setting.",
                    R.drawable.destination_placeholder, 35.5047, 11.0622,
                    "https://www.discovertunisia.com/en/discover/around-mahdia"),
            new Destination(
                    "gafsa_oasis", "Gafsa Oasis", "Gafsa", "Oasis & heritage",
                    "Discover Gafsa's historic Roman pools and colorful traditional weaving near Tunisia's desert edge.",
                    R.drawable.destination_placeholder, 34.4250, 8.7842,
                    "https://www.discovertunisia.com/en/discover/around-tozeur"),
            new Destination(
                    "tataouine_ksour", "Tataouine & the Ksour", "Tataouine", "Ksour & desert",
                    "Explore fortified Saharan granaries and mountain villages such as Chenini and Douiret.",
                    R.drawable.destination_placeholder, 32.9297, 10.4518,
                    "https://www.discovertunisia.com/en/discover/around-tataouine")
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
