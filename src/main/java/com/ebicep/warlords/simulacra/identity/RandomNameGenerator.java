package com.ebicep.warlords.simulacra.identity;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Supplier;

public class RandomNameGenerator {

    private static final ThreadLocalRandom RANDOM = ThreadLocalRandom.current();
    private static final Set<String> ACTIVE_NAMES = ConcurrentHashMap.newKeySet();

    private static final List<String> TITLE = List.of(
            "the", "mr", "mister", "keiser", "lil", "yn", "yng", "young", "sir", "soft");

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
            "ance", "ence", "gill", "kin", "bane", "void", "zoid", "zorg",

            "amp","emp","imp","ump","hop","hap","haz","ham","hal","hav",
            "har","hel","hell","stal","stall","still","spell","spill","skel","skull",
            "skill","sol","soc","sock","sal","strad","sac","sack","go","gor","gol","gal",
            "gil","gel","gen","gan","gem","maul","mul","mull","muck","mal","mac","mack",
            "macc", "mel","mill","mock","mist","mast","mesh","mash","lash","les","lick","lock",
            "luck","cent","can","con","com","col","coll","cull","clang","clam","clum",
            "crum","crumb","crom","bull","bill","bell","ball","bal","bel","den","dang",
            "ding","dink","dong","don","tink","twink","twing","twig","twang","tang","leg",
            "rap", "cag","keg","kregg","stock","flock","plink","plac","slack","slick","sling",
            "slouch","clang","ram","nig","skank","rev","dol","ver","wrap","warp","lor","mor",
            "fer","for","vor","lex","rex","nex","max","lax","bux","buck","flax","prat","prot",
            "brat","strat","strum","scrum","scram","strom",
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
            "x", "xX", "Xx", "xXx", "_", "__"
    );

    private static final List<String> POSTDECORATORS = List.of(
            "_", "__", "x", "xX", "Xx", "xXx", "_I", "_l", "_P", "z", "_Z"
    );

    private static final List<String> PREDECORATORS = List.of(
            "_", "x", "I_", "l_", "o", "o_", "s", "z","__"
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
            "ble","al","sque","quent","an","ful","less",
            "r","nt","like", "lly", "lesque", "us", "tent","lent",
            "nce","zza","sca","th","kin","tch","ch","dge","rous","tonic",
            "dacious","farious","rrant","llient","um","ctic","cal"
    );

    private static final List<String> CLIPPED_NOMINAL_SUFFIXES = List.of(
            "diction","rection","lection","section","ratio","fixion","xion"
    );

    private static final List<String> BINDINGS = List.of(
            "a","o","u","i","e" //e.g. hal-o-tonic, skel-a-dacious, cent-i-linguous, leg-e-farious
    );

    private static final List<String> ROOTS = List.of(
            "amp","emp","imp","ump","hop","hap","haz","ham","hal","hav",
            "har","hel","hell","stal","stall","still","spell","spill","skel","skull",
            "skill","sol","soc","sock","sal","strad","sac","sack","go","gor","gol","gal",
            "gil","gel","gen","gan","gem","maul","mul","mull","muck","mal","mac","mack",
            "macc", "mel","mill","mock","mist","mast","mesh","mash","lash","les","lick","lock",
            "luck","cent","can","con","com","col","coll","cull","clang","clam","clum",
            "crum","crumb","crom","bull","bill","bell","ball","bal","bel","den","dang",
            "ding","dink","dong","don","tink","twink","twing","twig","twang","tang","leg",
            "rap", "cag","keg","kregg","stock","flock","plink","plac","slack","slick","sling",
            "slouch","clang","ram","nig","skank","rev","dol","ver","wrap","warp","lor","mor",
            "fer","for","vor","lex","rex","nex","max","lax","bux","buck","flax","prat","prot",
            "brat","strat","strum","scrum","scram","strom",

            "mael","jail","hail","sail","bail","pail","cunt","tard","sop"
    );

    private static final List<String> EPITHET = List.of(
            "sleepy","angry","happy","tiny","mega",
            "super","cool","little","lil","big","smelly",
            "swift", "dark", "mysterious", "fuzzy", "lazy", "wild",
            "epic", "lonely", "lone", "toxic", "mute", "daft", "golden",
            "diamond", "jolly", "humble", "real","cold","silent","bloody","cursed",
            "fallen","rogue","tired","horny","dumb","soft","banana","mango","strawberry",
            "kiwi"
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
            "master","maxxer","lord","go","er","farmer","enjoyer","lover",
            "crusher", "destroyer"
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
            "yt", "hd", "xd"
    );

    private static final List<String> SOFTSLOP = List.of(
            "uwu", "owo", "rawr", "qwq", "dxd","twt","t_t","q_q","awa"
    );

    private static final List<String> PVP_SWEAT_PREFIX = List.of(
            "uhc"
    );

    private static final List<String> PVP_SWEAT_SUFFIX = List.of(
            "pvp", "mc", "sw", "bw", "v2"
    );

    private static final List<String> LINKER_ARTICLES = List.of(
            "the","el","al","ze","de","da","za"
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

    private static String dupeChar (String value, int pos){
        if (value.isEmpty() || pos<0 || pos >= value.length()) {
            return value;
        }

        return value.substring(0, pos+1)
                + value.charAt(pos)
                + value.substring(pos + 1);
    }

    private static String leet(String value) {
        StringBuilder result = new StringBuilder(value.length());

        for (char c : value.toCharArray()) {
            char replacement = switch (Character.toLowerCase(c)) {
                case 'o' -> '0';
                case 'e' -> '3';

                case 'a' -> '4';
                case 'i' -> '1';
                case 's' -> '5';
                case 't' -> '7';

                case 'b' -> '8';
                case 'g' -> '9';
                default -> c;
            };

            if(RANDOM.nextBoolean()){
                result.append(replacement != Character.toLowerCase(c)
                        && RANDOM.nextDouble() < 0.65 ? replacement : c
                );
            }
        }

        return result.toString();
    }

    private static String randomCapitalisation(String value) {
        StringBuilder result = new StringBuilder();

        for (char c : value.toCharArray()) {
            result.append(RANDOM.nextDouble() < 0.7
                    ? Character.toUpperCase(c)
                    : Character.toLowerCase(c)
            );
        }

        return result.toString();
    }

    private static String sertNum(String value) {
        int pos = RANDOM.nextInt(value.length() + 1);
        int number = RANDOM.nextInt(10);

        return value.substring(0, pos) + number + value.substring(pos);
    }

    private static String decorate(String value) {
        return switch (RANDOM.nextInt(6)) {
            case 0 -> pick(PREDECORATORS) + value;
            case 1 -> value + pick(POSTDECORATORS);
            case 2 -> circumdecorate(value);
            case 3 -> sertNum(value);
            default -> value;
        };
    }

    private static String circumdecorate(String value) {
        String decorator = pick(CIRCUMFIXES);
        String predec;
        String postdec;
        switch (decorator) {
            case "x" -> {
                predec = RANDOM.nextBoolean() ? "x" : "X";
                postdec = predec;
                return predec + value + postdec;
            }
            case "Xx" -> {
                predec = "Xx_";
                postdec = "_xX";
                return predec + value + postdec;
            }
            case "xX" -> {
                predec = "xX_";
                postdec = "_Xx";
                return predec + value + postdec;
            }
            case "xXx" -> {
                return decorator+"_"+value+"_"+decorator;
            }
            default -> {
                return decorator + value + decorator;
            }
        }
    }

    // decorate roll
    private static String dr(Supplier<String> generator){
        return RANDOM.nextBoolean() ? generator.get() : decorate(generator.get());
    }

    // random underscore roll, 50-50
    private static String ur(){
        return RANDOM.nextBoolean() ? "_":"";
    }

    private static String generate() {
        return switch (RANDOM.nextInt(14)) {
            case 0 -> dr(RandomNameGenerator::randomSyllableName);
            case 1 -> dr(()-> leet(pick(WORDS)) + ur() + leet(pick(WORDS)));
            case 2 -> dr(()-> leet(pick(ROOTS) + pick(SUFFIXES)));
            case 3 -> dr(()-> leet(sertNum(pick(WORDS))));
            case 4 -> dr(()-> leet(randomSyllableName() + pick(WORDS)));
            case 5 -> dr(()-> leet(pick(ROOTS) + pick(SYLLABLES)));
            case 6 -> dr(()-> leet(randomSyllableName() + (RANDOM.nextBoolean() ? "yy" : "zz")));
            case 7 -> dr(()-> leet((RANDOM.nextBoolean() ? pick(TITLE) : "")
                    + (RANDOM.nextBoolean() ? pick(QUANTIFIER) : "")
                    + randomSyllableName()
                    + (RANDOM.nextBoolean() ? pick(SUFFIXES) : "")));
            case 8 -> dr(()-> leet(pick(BRAINROT))+leet(pick(BRAINROT_SUFFIXES)));
            case 9 -> dr(()-> pick(TITLE)+leet(pick(EPITHET))+leet(pick(NAMES)));
            case 10 -> dr(()-> pick(PREFIXES)+pick(ROOTS)+pick(BINDINGS)+pick(CLIPPED_SUFFIXES));
            case 11 -> dr(()-> (RANDOM.nextBoolean() ? pick(AGGRANDISING) : "") + ur() + pick(GLUP_SHITTO));
            case 12 -> dr(()-> (RANDOM.nextBoolean() ? pick(AGGRANDISING) : pick(TITLE)) + ur() + pick(NAMES) + pick(POSTDECORATORS));
            default -> dr(()-> (pick(SYLLABLES)+pick(SYLLABLES)+(RANDOM.nextBoolean() ? "" : pick(SYLLABLES))+(RANDOM.nextBoolean() ? "" : pick(SUFFIXES))));
        };
    }

    public static String generateUnique() {
        for (int i = 0; i < 1000; i++) {
            String name = generate();

            if (name.length() > 16) {
                name = name.substring(0, 16);
            }

            if (name.matches("[a-zA-Z0-9_]{3,16}")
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