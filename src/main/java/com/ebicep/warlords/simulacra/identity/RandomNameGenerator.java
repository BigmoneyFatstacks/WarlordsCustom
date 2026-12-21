package com.ebicep.warlords.simulacra.identity;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

public class RandomNameGenerator {

    private static final ThreadLocalRandom RANDOM = ThreadLocalRandom.current();
    private static final Set<String> ACTIVE_NAMES = ConcurrentHashMap.newKeySet();

    private static final List<String> TITLE = List.of(
            "the", "mr", "mister", "keiser", "lil", "yn", "yng", "young", "sir");

    private static final String[] SYLLABLES = {
            "an", "ar", "ash", "ble", "cai", "com", "da",
            "dra", "el", "en", "er", "ess", "fen", "glenn",
            "hal", "ian", "in", "kai", "len", "li", "lor",
            "mar", "mi", "mon", "nar", "ny", "om", "quin",
            "quent", "ra", "ren", "res", "rin", "shan",
            "shin", "sum", "the", "to", "val", "var",
            "ver", "xan", "z", "zen", "dock", "dong",
            "ding", "king", "ing", "ong", "ung", "sung",
            "lang", "gane", "gand", "rend", "rick", "lick",
            "lesque", "usque", "ruse", "ore", "th", "y", "enza",
            "ance", "ence", "gill", "kin", "bane", "void", "zoid", "zorg"
    };

    private static final List<String> GLUP_SHITTO = List.of(
            "glorbo", "grong", "gronk", "jonx", "tubbo", "skeppy", "luffy", "pompom",
            "tonto", "tenten", "kaka", "coco", "koko", "blorfo", "zorpo", "crimbo",
            "zitty", "zappa", "jabbock", "rondo", "glimbo", "zarbo", "sloppa", "floppy",
            "schloppa", "goggy", "bongo", "dingus", "vaunt", "cribbity", "doggo"
    );

    private static final List<String> QUANTIFIER = List.of(
            "super", "very", "mega", "giga"
    );

    private static final List<String> AGGRANDISING = List.of(
            "super", "ultra", "mega", "giga", "uber", "hyper"
    );

    private static final List<String> CIRCUMFIXES = List.of(
            "x", "Xx", "xX", "xXx", "_", "__"
    );

    private static final List<String> POSTDECORATORS = List.of(
            "_", "__", "x", "xX", "Xx", "xXx", "_I", "_l", "_P", "z", "_Z"
    );

    private static final List<String> PREDECORATORS = List.of(
            "_", "__", "x", "xX", "Xx", "xXx", "I_", "l_", "o", "o_", "s", "z"
    );

    private static final List<String> PREFIXES = List.of(
            "un","in","omni","multi","mono","solo",
            "em","en","dis","mis","a","anti","ante","pro","pre"
    );

    private static final List<String> SUFFIXES = List.of(
            "able","ible","ive","al","ial","ish",
            "ing","en","esse","esque","quent","ian","ful","less",
            "er","or","ant","like","ly","lesque","y","ent","ence",
            "ance","enza","ore","th","kin","itch","ich","idge", "ous",
            "ious", "icious", "ed", "fast", "olous", "ongous", "inged",
            "lent", "arous", "tonic", "atonic", "dacious", "farious",
            "ius", "ium", "um", "us", "ic", "ectic", "ical"
    );

    private static final List<String> CLIPPED_SUFFIXES = List.of(
            "ble", "al", "sque", "quent", "an", "ful", "less",
            "r", "nt", "like", "lly", "lesque", "us", "tent", "lent",
            "nce", "zza", "sca", "th", "kin", "tch", "ch", "dge", "rous", "tonic",
            "dacious", "farious", "rrant", "llient", "um", "ctic", "cal"
    );

    private static final List<String> BINDINGS = List.of(
            "a","o","u","i","e" //e.g. hal-o-tonic, skel-a-dacious, cent-i-linguous, leg-e-farious
    );

    private static final List<String> ROOTS = List.of(
            "hal","skel","har","go","gor","gol","gal","maul","sol","soc","mocu",
            "cent","den","leg","rap","cag","keg","kregg","stock","flock","plink","plac","slack",
            "slick","sling","slouch","clang"
    );

    private static final List<String> EPITHET = List.of(
            "sleepy", "angry", "happy", "tiny", "mega",
            "super", "cool", "little", "lil", "big", "smelly",
            "swift", "dark", "mysterious", "fuzzy", "lazy", "wild",
            "epic", "lonely", "lone", "toxic", "mute", "daft", "golden",
            "diamond", "jolly", "humble", "real","cold","silent","bloody","cursed",
            "fallen","rogue"
    );

    private static final List<String> SHONEN_BUZZWORDS = List.of(
            "samurai", "genin", "chunin", "jonin", "ronin", "sannin", "hokage",
            "shinigami", "saiyan", "namekian", "android", "cyborg", "anbu", "kage", "shinobi",
            "jinchuriki", "arrancar", "zanpakuto", "titan", "warlord", "ghoul"
    );

    private static final List<String> ANIME_CLANS = List.of(
            "namikaze", "uchiha", "uzumaki", "hyuga"
    );

    private static final List<String> MILITARY_SHORT = List.of(
            "cpt", "sgt", "lt", "maj", "col", "gen"
    );

    private static final List<String> MILITARY_RANK = List.of(
            "captain", "sergeant", "officer", "commander", "admiral",
            "private", "lieutenant", "major", "colonel", "general", "ensign"
    );

    private static final List<String> WORDS = List.of(
            "penguin", "wolf", "minecart", "potato",
            "dragon", "panda", "frog", "unicorn", "enderman",
            "creeper", "sheep", "skeleton", "zombie",
            "cookie", "vex", "turtle", "banana", "pickle",
            "monkey", "rabbit", "melon", "scout", "rogue",
            "wizard", "ghost", "chicken", "squid", "muffin",
            "spoon", "beetle", "carrot", "fox", "moose", "aura"
    );

    private static final List<String> NAMES = List.of(
            "alex", "astolfo", "charlie", "george",
            "geoffrey", "jeff", "sam", "jordan", "taylor",
            "lindsey", "dmitr", "dimitry", "shchedrik", "ushenko",
            "kalv", "kevin", "drew", "andrew", "jorge", "hernandez",
            "garrix", "pepe", "gwendolyn", "angharad", "draig",
            "perez", "piedro", "peter", "dieter", "dietsch",
            "moliere", "santi", "gigi", "lodovico",
            "jamie", "morgan", "casey", "daniel", "oliver",
            "emily", "lucas", "noah", "mia", "ethan", "anrie",
            "preston", "ger", "todd", "clubberlang"
    );

    private static final List<String> BRAINROT = List.of(
            "rot","mog","rizz","edge","goon","cooked","cook","chopped","sigma"
    );

    private static final List<String> BRAINROT_SUFFIXES = List.of(
            "master","maxxer","lord","go","er","farmer","enjoyer","lover","crusher"
    );

    private static final List<String> YTSLOP_PREFIXES = List.of(
            "its","itz","da","not","im","ur"
    );

    private static final List<String> YTSLOP_VERBS = List.of(
            "plays", "playz", "gaming", "games", "does"
    );

    private static final List<String> YTSLOP_SECOND = List.of(
            "things", "games"
    );

    private static final List<String> YTSLOP_SUFFIX = List.of(
            "yt", "hd"
    );

    private static final List<String> PVP_SWEAT_PREFIX = List.of(
            "uhc"
    );

    private static final List<String> PVP_SWEAT_SUFFIX = List.of(
            "pvp", "mc", "sw", "bw", "v2"
    );

    private static <T> T pick(List<T> values) {
        return values.get(RANDOM.nextInt(values.size()));
    }

    private static String pick(String[] values){
        return values[RANDOM.nextInt(values.length)];
    }

    private static String randomSyllableName(){
        StringBuilder name = new StringBuilder();
        int count = RANDOM.nextInt(2, 6);
        for(int i=0; i<count; i++){
            name.append(pick(SYLLABLES));
        }
        String result = name.toString();
        if(RANDOM.nextBoolean()){
            result = Character.toUpperCase(result.charAt(0))+result.substring(1);
        }
        return result;
    }

    private static String capitalise(String value) {
        return Character.toUpperCase(value.charAt(0))
                + value.substring(1);
    }

    private static String generate() {
        return switch (RANDOM.nextInt(17)) {
            case 0 -> randomSyllableName();
            case 1 -> pick(WORDS) + pick(WORDS);
            case 2 -> pick(ROOTS) + pick(SUFFIXES);
            case 3 -> pick(PREDECORATORS) + "_" + pick(WORDS);
            case 4 -> pick(WORDS) + RANDOM.nextInt(10, 1000);
            case 5 -> pick(CIRCUMFIXES) + "_" + pick(WORDS) + "_" + pick(CIRCUMFIXES);
            case 6 -> pick(WORDS) + pick(WORDS)
                    + (RANDOM.nextBoolean() ? "_" : "")
                    + RANDOM.nextInt(10, 1000);
            case 7 -> pick(PREDECORATORS) + pick(WORDS);

            case 8 -> pick(WORDS).toLowerCase(Locale.ROOT)
                    + (RANDOM.nextBoolean() ? "_" : "")
                    + RANDOM.nextInt(10, 100);

            case 9 -> randomSyllableName()
                    + (RANDOM.nextBoolean() ? "yy" : "zz");

            case 10 -> (RANDOM.nextBoolean() ? pick(TITLE) : "")
                    + (RANDOM.nextBoolean() ? pick(QUANTIFIER) : "")
                    + randomSyllableName()
                    + (RANDOM.nextBoolean() ? pick(SUFFIXES) : "");
            case 11 -> pick(BRAINROT)+pick(BRAINROT_SUFFIXES);
            case 12 -> pick(TITLE)+pick(EPITHET)+pick(NAMES);
            case 13 -> pick(PREFIXES)+pick(ROOTS)+pick(BINDINGS)+pick(CLIPPED_SUFFIXES);
            case 14 -> (RANDOM.nextBoolean() ? pick(AGGRANDISING) : "") + pick(GLUP_SHITTO);
            case 15 -> (RANDOM.nextBoolean() ? pick(AGGRANDISING) : pick(TITLE)) + pick(NAMES) + POSTDECORATORS;
            default -> pick(WORDS) + "_";
        };
    }

    public static String generateUnique() {
        for (int i = 0; i < 1000; i++) {
            String name = generate();

            if (name.length() > 16) {
                name = name.substring(0, 16);
            }

            if (name.matches("[a-zA-Z0-9_]{1,16}")
                    && ACTIVE_NAMES.add(name.toLowerCase(Locale.ROOT))) {
                return name;
            }
        }

        throw new IllegalStateException(
                "Could not generate a unique simulacrum name"
        );
    }

    public static void release(String name) {
        ACTIVE_NAMES.remove(name.toLowerCase(Locale.ROOT));
    }

}

// GlennDaMightyy, super_Hjalx1, xXx_C00D_xXx, _PY7ASUHVARNA_
// mamaaamannnn, anrie, SuperHungryBlob, l88b__, _thes0rcerer,
// _themaster8, valeriePlayzz_258, val_the_Good, oSumo,
// bleednFING4RZlll, _cQmmie, R3sonantGaming, to0dl_P, sssZsZzZs, Quentupial, sh1nverness
// compound types: GlennDaMighty, Bob_the_TAlll, PanchoLaQuiza, RhochYGwyn, nervesOfSteel
// possessive types: wrathOfAres, marcoDiTalla, GigiDaLacco
// DiGrasso, DaVinci, DeMarcus, DesMoines, AlKhwarizmi, ElPatito, -ito, -cito...
// Claxter, Rizzical