package app.timeblock.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.ui.graphics.vector.ImageVector
import java.text.Normalizer

/**
 * Icons a block can use, plus the keywords that pick them automatically from the block's title.
 * Keywords are lowercase and accent free. English and French are both covered.
 */
object IconCatalog {

    class Entry(
        val key: String,
        val icon: ImageVector,
        val colorIndex: Int,
        val keywords: List<String>,
    )

    const val DEFAULT_KEY = "task"

    val entries: List<Entry> = listOf(
        Entry("gym", Icons.Rounded.FitnessCenter, 0, listOf("gym", "workout", "lift", "lifting", "weights", "musculation", "muscu", "salle", "crossfit", "training", "entrainement", "push", "pull", "legs", "squat", "bench")),
        Entry("run", Icons.Rounded.DirectionsRun, 0, listOf("run", "running", "jog", "jogging", "course", "courir", "footing", "sprint", "cardio")),
        Entry("bike", Icons.Rounded.DirectionsBike, 0, listOf("bike", "cycling", "velo", "cycle", "ride", "spinning")),
        Entry("swim", Icons.Rounded.Pool, 5, listOf("swim", "swimming", "pool", "natation", "nager", "piscine")),
        Entry("hike", Icons.Rounded.Hiking, 3, listOf("hike", "hiking", "rando", "randonnee", "trek", "mountain", "montagne")),
        Entry("walk", Icons.Rounded.DirectionsWalk, 3, listOf("walk", "walking", "marche", "promenade", "balade", "stroll", "steps")),
        Entry("yoga", Icons.Rounded.SelfImprovement, 4, listOf("yoga", "meditate", "meditation", "mediter", "breathe", "breathing", "respiration", "stretch", "stretching", "etirement", "mindfulness", "pilates")),
        Entry("football", Icons.Rounded.SportsSoccer, 3, listOf("football", "soccer", "foot", "futsal")),
        Entry("tennis", Icons.Rounded.SportsTennis, 3, listOf("tennis", "padel", "squash", "badminton")),
        Entry("basketball", Icons.Rounded.SportsBasketball, 1, listOf("basket", "basketball")),
        Entry("martial", Icons.Rounded.SportsMma, 0, listOf("boxing", "boxe", "mma", "judo", "karate", "jiu", "bjj", "kickboxing", "martial")),
        Entry("wake", Icons.Rounded.WbSunny, 2, listOf("wake", "wakeup", "rise", "morning", "reveil", "lever", "matin", "sunrise")),
        Entry("sleep", Icons.Rounded.Bedtime, 6, listOf("sleep", "bed", "bedtime", "nap", "dormir", "sommeil", "coucher", "sieste", "night", "nuit")),
        Entry("breakfast", Icons.Rounded.BreakfastDining, 2, listOf("breakfast", "dejeuner", "petit", "brunch")),
        Entry("lunch", Icons.Rounded.LunchDining, 1, listOf("lunch", "diner", "midi", "repas", "meal", "eat", "manger")),
        Entry("dinner", Icons.Rounded.DinnerDining, 1, listOf("dinner", "souper", "supper")),
        Entry("cook", Icons.Rounded.SoupKitchen, 1, listOf("cook", "cooking", "cuisine", "cuisiner", "meal prep", "prep", "recette", "recipe", "bake", "baking")),
        Entry("coffee", Icons.Rounded.LocalCafe, 1, listOf("coffee", "cafe", "tea", "pause", "break")),
        Entry("drinks", Icons.Rounded.LocalBar, 7, listOf("drink", "drinks", "bar", "beer", "biere", "apero", "aperitif", "wine", "vin", "party", "soiree", "fete")),
        Entry("water", Icons.Rounded.WaterDrop, 5, listOf("water", "eau", "hydrate", "hydratation")),
        Entry("shower", Icons.Rounded.Shower, 5, listOf("shower", "douche", "bath", "bain", "skincare", "groom", "routine")),
        Entry("clean", Icons.Rounded.CleaningServices, 4, listOf("clean", "cleaning", "menage", "nettoyer", "nettoyage", "tidy", "ranger", "rangement", "vacuum", "aspirateur", "dishes", "vaisselle")),
        Entry("laundry", Icons.Rounded.LocalLaundryService, 4, listOf("laundry", "lessive", "linge", "wash", "washing")),
        Entry("shopping", Icons.Rounded.ShoppingCart, 1, listOf("shop", "shopping", "groceries", "grocery", "courses", "supermarche", "migros", "coop", "denner", "aldi", "lidl", "achats", "market", "marche")),
        Entry("work", Icons.Rounded.Work, 5, listOf("work", "job", "travail", "boulot", "office", "bureau", "taf")),
        Entry("meeting", Icons.Rounded.Groups, 5, listOf("meeting", "meet", "reunion", "standup", "sync", "call", "appel", "zoom", "teams", "interview", "entretien")),
        Entry("email", Icons.Rounded.Email, 5, listOf("email", "mail", "mails", "emails", "inbox", "courrier")),
        Entry("code", Icons.Rounded.Code, 6, listOf("code", "coding", "coder", "programming", "dev", "develop", "debug", "programmation", "project", "projet", "side")),
        Entry("study", Icons.Rounded.School, 6, listOf("study", "studying", "etudier", "etude", "revision", "reviser", "class", "cours", "lecture", "school", "ecole", "uni", "university", "exam", "examen", "homework", "devoirs", "learn", "apprendre")),
        Entry("read", Icons.Rounded.MenuBook, 6, listOf("read", "reading", "lire", "lecture", "book", "livre", "books", "kindle")),
        Entry("write", Icons.Rounded.EditNote, 6, listOf("write", "writing", "ecrire", "ecriture", "journal", "journaling", "diary", "blog", "notes")),
        Entry("language", Icons.Rounded.Translate, 4, listOf("language", "langue", "duolingo", "english", "anglais", "spanish", "espagnol", "german", "allemand", "italian", "italien", "japanese", "japonais", "french", "francais")),
        Entry("music", Icons.Rounded.MusicNote, 7, listOf("music", "musique", "guitar", "guitare", "piano", "practice", "sing", "chant", "drums", "batterie", "violin", "violon")),
        Entry("art", Icons.Rounded.Brush, 7, listOf("art", "draw", "drawing", "dessin", "dessiner", "paint", "painting", "peinture", "sketch", "design")),
        Entry("photo", Icons.Rounded.PhotoCamera, 7, listOf("photo", "photography", "photographie", "camera", "edit", "editing", "video")),
        Entry("game", Icons.Rounded.SportsEsports, 6, listOf("game", "games", "gaming", "jeu", "jeux", "play", "jouer", "playstation", "xbox", "switch", "steam")),
        Entry("movie", Icons.Rounded.Movie, 7, listOf("movie", "movies", "film", "films", "cinema", "netflix", "series", "serie", "tv", "watch", "youtube")),
        Entry("podcast", Icons.Rounded.Headphones, 7, listOf("podcast", "audiobook", "listen", "ecouter")),
        Entry("social", Icons.Rounded.People, 7, listOf("friends", "friend", "amis", "ami", "family", "famille", "date", "hangout", "visit", "visite", "parents", "copine", "copain")),
        Entry("phone", Icons.Rounded.Call, 3, listOf("phone", "telephone", "tel", "facetime", "whatsapp")),
        Entry("commute", Icons.Rounded.DirectionsCar, 8, listOf("commute", "drive", "driving", "car", "voiture", "conduire", "trajet", "transport")),
        Entry("train", Icons.Rounded.Train, 8, listOf("train", "tram", "bus", "metro", "cff", "sbb")),
        Entry("travel", Icons.Rounded.Flight, 5, listOf("travel", "flight", "fly", "vol", "avion", "voyage", "airport", "aeroport", "trip", "vacances", "vacation", "holiday")),
        Entry("doctor", Icons.Rounded.LocalHospital, 0, listOf("doctor", "docteur", "medecin", "hospital", "hopital", "dentist", "dentiste", "appointment", "rdv", "rendez", "physio", "therapy", "therapie", "checkup")),
        Entry("meds", Icons.Rounded.Medication, 0, listOf("meds", "medication", "medicament", "medicaments", "pill", "pills", "vitamin", "vitamins", "vitamines", "supplements")),
        Entry("spa", Icons.Rounded.Spa, 4, listOf("spa", "massage", "sauna", "relax", "chill", "detente", "rest", "repos")),
        Entry("pets", Icons.Rounded.Pets, 1, listOf("dog", "chien", "cat", "chat", "pet", "pets", "vet", "veterinaire")),
        Entry("kids", Icons.Rounded.ChildCare, 2, listOf("kids", "kid", "enfants", "enfant", "baby", "bebe", "school run", "creche", "daycare")),
        Entry("garden", Icons.Rounded.Yard, 3, listOf("garden", "gardening", "jardin", "jardinage", "plants", "plantes", "water plants")),
        Entry("diy", Icons.Rounded.Handyman, 8, listOf("diy", "fix", "repair", "reparer", "bricolage", "build", "construire")),
        Entry("finance", Icons.Rounded.Savings, 3, listOf("budget", "finance", "finances", "money", "argent", "bills", "factures", "taxes", "impots", "bank", "banque", "invest", "investing")),
        Entry("plan", Icons.Rounded.EventNote, 8, listOf("plan", "planning", "planifier", "review", "weekly", "agenda", "organize", "organiser", "todo")),
        Entry("think", Icons.Rounded.Psychology, 6, listOf("think", "reflect", "reflection", "brainstorm", "ideas", "idees", "focus", "deep")),
        Entry("church", Icons.Rounded.Church, 2, listOf("church", "eglise", "mass", "messe", "pray", "prayer", "priere")),
        Entry("birthday", Icons.Rounded.Cake, 7, listOf("birthday", "anniversaire", "anniv", "cake", "gateau")),
        Entry("home", Icons.Rounded.Home, 8, listOf("home", "maison", "house", "chores", "taches")),
        Entry(DEFAULT_KEY, Icons.Rounded.TaskAlt, BlockColors.DEFAULT, emptyList()),
    )

    private val byKey = entries.associateBy { it.key }

    fun entry(key: String): Entry = byKey[key] ?: byKey.getValue(DEFAULT_KEY)
    fun icon(key: String): ImageVector = entry(key).icon

    /**
     * Words that hint at a block but rarely name the activity itself ("Morning run" is a run).
     * They only pick the icon when nothing else in the title matches.
     */
    private val weakKeywords = setOf(
        "morning", "matin", "night", "nuit", "routine", "break", "pause", "deep", "focus",
        "side", "project", "projet", "practice", "push", "pull", "watch", "play", "date",
    )

    /**
     * Picks an icon for a title, or null when no keyword matches.
     * Exact words beat prefixes ("courses" is shopping, not "course"), strong keywords beat weak ones,
     * and later words win ties, since English puts the activity last ("Morning run").
     */
    fun suggest(title: String): Entry? {
        val text = normalize(title)
        if (text.isBlank()) return null
        entries.firstOrNull { e -> e.keywords.any { ' ' in it && text.contains(it) } }?.let { return it }
        val words = text.split(Regex("[^a-z0-9]+")).filter { it.isNotEmpty() }
        var best: Entry? = null
        var bestScore = -1
        words.forEachIndexed { position, word ->
            for (e in entries) {
                for (kw in e.keywords) {
                    if (' ' in kw) continue
                    val exact = word == kw
                    if (!exact && !isPrefixMatch(word, kw)) continue
                    val score = (if (kw in weakKeywords) 0 else 1000) + (if (exact) 100 else 0) + position
                    if (score > bestScore) { best = e; bestScore = score }
                }
            }
        }
        return best
    }

    // "running" -> "run", "workouts" -> "workout". Short keywords need an exact hit.
    private fun isPrefixMatch(word: String, keyword: String): Boolean =
        keyword.length >= 3 && word.startsWith(keyword) && word.length - keyword.length <= 3

    private fun normalize(s: String): String =
        Normalizer.normalize(s.lowercase(), Normalizer.Form.NFD).replace(Regex("\\p{Mn}+"), "")
}
