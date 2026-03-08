package typingspeedtester;

public class Sentences {
    public static final String[][] DATA = {
        // EASY
        {
            "The cat sat on the mat.",
            "She sells sea shells by the sea shore.",
            "The dog ran to the park.",
            "I love to eat fresh fruit every day.",
            "The sun rose above the hills.",
            "He kicked the ball over the fence.",
            "Birds fly high in the blue sky.",
            "We went for a walk in the park.",
            "The moon shines bright at night.",
            "My dog loves to play in the rain.",
            "She read a book by the fire.",
            "The kids played in the yard all day.",
            "He woke up early every morning.",
            "The flowers bloom in the spring.",
            "I drink coffee every single morning.",
            "The train arrived right on time.",
            "She smiled and waved at her friend.",
            "The baby laughed at the funny face.",
            "We cooked dinner together at home.",
            "He tied his shoes before the race."
        },
        // MEDIUM
        {
            "Practice makes perfect and consistency is the key to mastery.",
            "The quick brown fox jumps over the lazy dog near the riverbank.",
            "Typing fast and accurately is a skill that improves with daily practice.",
            "The best way to predict the future is to create it yourself.",
            "Every expert was once a beginner who refused to give up on their dreams.",
            "Success is not final and failure is not fatal; courage is what counts.",
            "The only way to do great work is to love what you do every single day.",
            "Innovation distinguishes between a leader and a follower in every field.",
            "The journey of a thousand miles begins with a single determined step.",
            "Knowledge is power, but enthusiasm pulls the switch and starts the engine.",
            "In the middle of every difficulty lies an opportunity waiting to be found.",
            "Life is what happens when you are busy making other plans for the future.",
            "The greatest glory in living lies not in never falling but in rising again.",
            "Your time is limited so do not waste it living someone else's life at all.",
            "Spread love everywhere you go and let no one leave without feeling happier.",
            "When you reach the end of your rope, tie a knot in it and hang on tight.",
            "Always remember that you are absolutely unique just like everyone else too.",
            "Do not go where the path may lead; go where there is no path and leave a trail.",
            "You will face many defeats in life but never let yourself be defeated by them.",
            "The secret of getting ahead is getting started on whatever matters to you most."
        },
        // HARD
        {
            "Sphinx of black quartz, judge my vow. Pack my box with five dozen liquor jugs.",
            "Photosynthesis is the process by which plants convert sunlight into chemical energy stored as glucose.",
            "The Byzantine Empire, also known as the Eastern Roman Empire, lasted for over a thousand years.",
            "Quantum entanglement is a phenomenon where two particles remain interconnected regardless of the distance separating them.",
            "The mitochondria, often called the powerhouse of the cell, generates ATP through oxidative phosphorylation.",
            "Parallelism in programming refers to the simultaneous execution of multiple computational processes to improve efficiency.",
            "The Renaissance period, spanning the 14th through 17th centuries, marked a cultural rebirth across Europe.",
            "Cryptography involves the practice and study of techniques for secure communication in the presence of adversaries.",
            "The Fibonacci sequence, where each number is the sum of the two preceding ones, appears throughout nature.",
            "Socioeconomic disparities in education create systemic barriers that perpetuate cycles of inequality across generations.",
            "The electromagnetic spectrum encompasses radio waves, microwaves, infrared, visible light, ultraviolet, X-rays, and gamma rays.",
            "Neural networks are computational models inspired by the structure and function of biological brains in humans.",
            "The principle of Occam's razor states that among competing hypotheses, the one with fewest assumptions is preferred.",
            "Existentialism is a philosophical movement emphasizing individual freedom, choice, and responsibility in an indifferent universe.",
            "The double helix structure of DNA was discovered by Watson and Crick in 1953, revolutionizing molecular biology.",
            "Thermodynamics is governed by four fundamental laws that describe how thermal energy is converted in physical systems.",
            "Anthropomorphism is the attribution of human characteristics or emotions to non-human entities or abstract concepts.",
            "The Heisenberg uncertainty principle states that the position and momentum of a particle cannot both be precisely determined.",
            "Bureaucratic inefficiencies frequently undermine organizational productivity through excessive red tape and procedural redundancy.",
            "Epistemology, the branch of philosophy concerned with the theory of knowledge, questions what we can truly know and how."
        }
    };

    public static final String[] DIFF_NAMES  = {"EASY", "MEDIUM", "HARD"};
    public static final int[]    DIFF_TIMES  = {45, 60, 90};

    public static String getRandom(int difficulty) {
        String[] pool = DATA[difficulty];
        return pool[(int)(Math.random() * pool.length)];
    }
}
