package com.example.data

object CurriculumCatalog {

    val foundationalCourses: List<CourseBundle> = listOf(
        CourseBundle(
            id = "hsc_physics_mechanics",
            title = "HSC Physics I: Mechanics & Oscillations",
            subtitle = "Vectors, Newtonian Dynamics, Gravitation & SHM",
            discipline = Discipline.PHYSICS,
            track = AcademicTrack.HSC,
            instructorName = "Dr. Farhan Chowdhury",
            instructorTitle = "Senior Faculty · Dhaka Science Atelier",
            feeBdt = 0,
            durationHours = 28,
            summary = "A rigorous visual and mathematical treatise on HSC Physics Paper I designed for Board A+ mastery and engineering admission readiness.",
            lessons = listOf(
                LessonItem(
                    id = "phy_m1",
                    moduleNumber = "CH-01",
                    title = "Vector Calculus & River-Boat Kinematics",
                    durationMinutes = 25,
                    keyConcept = "Relative velocity decomposition across orthogonal river axes",
                    formulaHighlight = "t_min = d / (v · sin θ)  |  Drift x = (u + v·cos θ)·t",
                    readingBody = "In Bangladesh HSC board and BUET admission problems, river-crossing questions test whether you separate orthogonal displacement from downstream drift. Always align the y-axis across the river width d and compute crossing time solely from the perpendicular boat velocity component v·sin(θ). Zero drift occurs only when v > u and cos(θ) = -u / v."
                ),
                LessonItem(
                    id = "phy_m2",
                    moduleNumber = "CH-02",
                    title = "Rotational Inertia & Torque Equilibrium",
                    durationMinutes = 30,
                    keyConcept = "Parallel and perpendicular axis theorems for rigid bodies",
                    formulaHighlight = "I = I_cm + M·d²  |  τ = I·α  |  L = I·ω",
                    readingBody = "Conservation of angular momentum governs everything from spinning skaters to planetary orbits. Remember that for a solid sphere rolling without slipping on an incline of angle φ, translational acceleration is reduced to a = g·sin(φ) / (1 + I/(M·R²)) = (5/7)·g·sin(φ)."
                ),
                LessonItem(
                    id = "phy_m3",
                    moduleNumber = "CH-03",
                    title = "Gravitation, Escape Velocity & Satellites",
                    durationMinutes = 22,
                    keyConcept = "Geostationary orbital energy and binding work",
                    formulaHighlight = "v_e = √(2GM/R) = √(2gR)  |  T² = (4π²/GM)·r³",
                    readingBody = "Total mechanical energy of an orbiting satellite is always negative (-GMm / 2r), equal to half its potential energy. Escape velocity from Earth's surface (~11.2 km/s) is √2 times the low-Earth orbital speed."
                ),
                LessonItem(
                    id = "phy_m4",
                    moduleNumber = "CH-04",
                    title = "Simple Harmonic Motion & Phase Portrait",
                    durationMinutes = 26,
                    keyConcept = "Restoring acceleration proportional to negative displacement",
                    formulaHighlight = "a = -ω²x  |  v = ω·√(A² - x²)  |  T = 2π·√(L/g)",
                    readingBody = "At the mean position (x = 0), kinetic energy peaks while potential energy is zero. At extreme amplitude (x = ±A), restoring force and potential energy reach their maxima. Doubling pendulum length increases period by √2."
                )
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "q_phy_1",
                    prompt = "A boat rows at 10 km/h perpendicular to a river flowing at 6 km/h. What angle upstream from the perpendicular minimizes crossing time?",
                    options = listOf("0° (straight across)", "36.9° upstream", "53.1° upstream", "90° upstream"),
                    correctIndex = 0,
                    explanation = "Minimum time requires maximizing the velocity component perpendicular to the bank (v·sin θ), which happens at θ = 90° to the bank (0° from perpendicular)."
                ),
                QuizQuestion(
                    id = "q_phy_2",
                    prompt = "If Earth's radius shrinks by 1% while mass stays constant, how does surface escape velocity change?",
                    options = listOf("Increases by ~0.5%", "Decreases by ~0.5%", "Increases by ~1%", "Remains unchanged"),
                    correctIndex = 0,
                    explanation = "Since v_e ∝ R^(-1/2), a 1% decrease in R increases v_e by approximately (1/2) × 1% = 0.5%."
                ),
                QuizQuestion(
                    id = "q_phy_3",
                    prompt = "In SHM of amplitude A, at what displacement is kinetic energy equal to three times potential energy?",
                    options = listOf("A / 2", "A / √2", "A / 3", "√3·A / 2"),
                    correctIndex = 0,
                    explanation = "K = 3U implies (A² - x²) = 3x², so 4x² = A² and x = A/2."
                ),
                QuizQuestion(
                    id = "q_phy_4",
                    prompt = "What is the moment of inertia of a uniform thin rod of mass M and length L about one end?",
                    options = listOf("(1/12)ML²", "(1/3)ML²", "(1/2)ML²", "(2/5)ML²"),
                    correctIndex = 1,
                    explanation = "By the parallel axis theorem: I = (1/12)ML² + M(L/2)² = (1/3)ML²."
                )
            )
        ),
        CourseBundle(
            id = "admission_higher_math_calc",
            title = "BUET & DU Math Studio: Calculus & Conics",
            subtitle = "Limits, Definite Integrals, Tangents & Parabolas",
            discipline = Discipline.MATHEMATICS,
            track = AcademicTrack.ADMISSION,
            instructorName = "Nusrat Jahan Mim",
            instructorTitle = "Admission Math Mentor · BUET Alumna",
            feeBdt = 1250,
            durationHours = 36,
            summary = "High-yield problem architecture for engineering and university admission exams, emphasizing geometric intuition and rapid substitution techniques.",
            lessons = listOf(
                LessonItem(
                    id = "mat_m1",
                    moduleNumber = "CH-01",
                    title = "Indeterminate Limits & Series Expansion",
                    durationMinutes = 24,
                    keyConcept = "Maclaurin shortcuts for 0/0 and 1^∞ forms",
                    formulaHighlight = "lim(x→0) (1 + ax)^(b/x) = e^(ab)",
                    readingBody = "Admission MCQs reward speed and precision. For 1^∞ indeterminate forms, rewrite f(x)^g(x) directly as exp(lim g(x)·(f(x) - 1)). Always verify domain continuity before applying L'Hôpital's rule."
                ),
                LessonItem(
                    id = "mat_m2",
                    moduleNumber = "CH-02",
                    title = "King's Property in Definite Integration",
                    durationMinutes = 28,
                    keyConcept = "Symmetry cancellation over [a, b] and [0, π/2]",
                    formulaHighlight = "∫₀ᵃ f(x)dx = ∫₀ᵃ f(a - x)dx",
                    readingBody = "Whenever you see sinⁿ(x) / (sinⁿ(x) + cosⁿ(x)) integrated from 0 to π/2, apply King's property f(x) → f(π/2 - x). Adding the original and transformed integrals collapses the integrand to 1, yielding π/4 regardless of n."
                ),
                LessonItem(
                    id = "mat_m3",
                    moduleNumber = "CH-03",
                    title = "Conic Sections: Tangents & Focal Chords",
                    durationMinutes = 32,
                    keyConcept = "Condition of tangency for y = mx + c",
                    formulaHighlight = "Parabola: c = a/m  |  Ellipse: c² = a²m² + b²",
                    readingBody = "Every conic tangent problem reduces to substituting y = mx + c and setting discriminant Δ = 0, or recalling the direct tangency formula. For a focal chord of y² = 4ax with parameter endpoints t₁ and t₂, remember t₁·t₂ = -1."
                )
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "q_mat_1",
                    prompt = "Evaluate ∫₀^(π/2) √sin(x) / (√sin(x) + √cos(x)) dx.",
                    options = listOf("π / 2", "π / 4", "1 / 2", "π / 8"),
                    correctIndex = 1,
                    explanation = "By King's property (x → π/2 - x), I + I = ∫₀^(π/2) 1 dx = π/2, so I = π/4."
                ),
                QuizQuestion(
                    id = "q_mat_2",
                    prompt = "What is the value of lim(x→0) (1 + 3x)^(2/x)?",
                    options = listOf("e²", "e³", "e⁵", "e⁶"),
                    correctIndex = 3,
                    explanation = "Using lim(x→0) (1 + ax)^(b/x) = e^(ab), we get e^(3×2) = e⁶."
                ),
                QuizQuestion(
                    id = "q_mat_3",
                    prompt = "If t₁ and t₂ are the parameters of the endpoints of a focal chord of y² = 4ax, then t₁·t₂ equals:",
                    options = listOf("1", "-1", "0", "2a"),
                    correctIndex = 1,
                    explanation = "A chord joining t₁ and t₂ passes through focus (a, 0) if and only if t₁·t₂ = -1."
                )
            )
        ),
        CourseBundle(
            id = "ssc_ict_logic_c",
            title = "SSC & HSC ICT: Number Systems, Logic & C",
            subtitle = "Binary Arithmetic, Boolean Gates, HTML & C Loops",
            discipline = Discipline.ICT,
            track = AcademicTrack.SSC,
            instructorName = "Tanvir Ahmed",
            instructorTitle = "Lecturer in Computing · Sylhet",
            feeBdt = 0,
            durationHours = 18,
            summary = "Crystal-clear mastery of ICT Chapters 3–5 covering 2's complement, universal NAND/NOR gate synthesis, and structured C programming.",
            lessons = listOf(
                LessonItem(
                    id = "ict_m1",
                    moduleNumber = "CH-01",
                    title = "Base Conversions & 2's Complement",
                    durationMinutes = 20,
                    keyConcept = "Signed integer representation in 8-bit registers",
                    formulaHighlight = "2's Complement = (1's Complement) + 1",
                    readingBody = "To subtract B from A inside an 8-bit ALU, compute A + (-B) using 2's complement. Invert every bit of B and add 1; discard any carry beyond the 8th bit. The MSB (sign bit) is 1 for negative values."
                ),
                LessonItem(
                    id = "ict_m2",
                    moduleNumber = "CH-02",
                    title = "Boolean Algebra & De Morgan's Laws",
                    durationMinutes = 22,
                    keyConcept = "Implementing any Boolean expression using only NAND gates",
                    formulaHighlight = "(A + B)' = A' · B'  |  (A · B)' = A' + B'",
                    readingBody = "NAND and NOR are universal gates. Applying De Morgan's theorem twice transforms any Sum-of-Products expression into a two-level NAND-NAND network, minimizing transistor count."
                ),
                LessonItem(
                    id = "ict_m3",
                    moduleNumber = "CH-03",
                    title = "C Programming: Series Loops & Conditionals",
                    durationMinutes = 25,
                    keyConcept = "for vs while loops for board creative questions",
                    formulaHighlight = "for(i = 1; i <= n; i++) { sum += i * i; }",
                    readingBody = "NCTB board creative questions frequently ask you to trace or rewrite series summations between for, while, and do-while loops. Remember that do-while executes at least once even if the condition is initially false."
                )
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "q_ict_1",
                    prompt = "What is the hexadecimal equivalent of binary (11011010)₂?",
                    options = listOf("DA", "CA", "B6", "EA"),
                    correctIndex = 0,
                    explanation = "Grouping in nibbles: 1101 = 13 (D) and 1010 = 10 (A), giving (DA)₁₆."
                ),
                QuizQuestion(
                    id = "q_ict_2",
                    prompt = "Which pair of logic gates are known as Universal Gates?",
                    options = listOf("AND & OR", "XOR & XNOR", "NAND & NOR", "NOT & AND"),
                    correctIndex = 2,
                    explanation = "Both NAND and NOR can implement NOT, AND, and OR, making them universal."
                ),
                QuizQuestion(
                    id = "q_ict_3",
                    prompt = "How many times does a do-while loop execute if its condition is false from the start?",
                    options = listOf("0 times", "1 time", "2 times", "Infinite times"),
                    correctIndex = 1,
                    explanation = "A do-while loop is exit-controlled, so its body executes at least once."
                )
            )
        ),
        CourseBundle(
            id = "hsc_biology_genetics",
            title = "Medical Prep Biology: Cell, Genetics & Circulation",
            subtitle = "DNA Replication, Cardiac Cycle & Enzyme Kinetics",
            discipline = Discipline.BIOLOGY,
            track = AcademicTrack.ADMISSION,
            instructorName = "Dr. Samira Karim",
            instructorTitle = "MBBS, Academic Biology Lead · Dhaka",
            feeBdt = 950,
            durationHours = 24,
            summary = "High-precision Medical Admission preparation anchored directly to standard textbook lines, diagrams, and physiological sequences.",
            lessons = listOf(
                LessonItem(
                    id = "bio_m1",
                    moduleNumber = "CH-01",
                    title = "DNA Replication & Transcription Polarity",
                    durationMinutes = 22,
                    keyConcept = "5'→3' synthesis direction and Okazaki fragments",
                    formulaHighlight = "Leading strand: continuous 5'→3' | Lagging: Okazaki + Ligase",
                    readingBody = "DNA polymerase III can only add deoxyribonucleotides to a free 3'-OH group. Consequently, the leading strand grows continuously toward the replication fork while the lagging strand forms Okazaki fragments joined by DNA ligase."
                ),
                LessonItem(
                    id = "bio_m2",
                    moduleNumber = "CH-02",
                    title = "Human Cardiac Cycle & Nodal Conduction",
                    durationMinutes = 24,
                    keyConcept = "0.8 second cycle across atrial and ventricular systole",
                    formulaHighlight = "SA Node → AV Node → Bundle of His → Purkinje Fibers",
                    readingBody = "In a healthy adult resting at 75 bpm, one cardiac cycle spans 0.8 seconds: atrial systole (0.1s), ventricular systole (0.3s), and joint diastole (0.4s). The 'lub' sound marks AV valve closure; 'dub' marks semilunar valve closure."
                )
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "q_bio_1",
                    prompt = "Which enzyme joins Okazaki fragments on the lagging DNA strand?",
                    options = listOf("Helicase", "DNA Ligase", "RNA Primase", "Topoisomerase"),
                    correctIndex = 1,
                    explanation = "DNA Ligase seals phosphodiester nicks between adjacent Okazaki fragments."
                ),
                QuizQuestion(
                    id = "q_bio_2",
                    prompt = "What is the standard duration of ventricular systole in a 0.8s cardiac cycle?",
                    options = listOf("0.1 sec", "0.3 sec", "0.5 sec", "0.7 sec"),
                    correctIndex = 1,
                    explanation = "Ventricular systole lasts 0.3 seconds, while ventricular diastole lasts 0.5 seconds."
                )
            )
        ),
        CourseBundle(
            id = "hsc_bangla_english_rhetoric",
            title = "Bangla Sahitya & Academic Rhetoric",
            subtitle = "Literary Criticism, Essay Craft & DU Kha-Unit Prep",
            discipline = Discipline.HUMANITIES,
            track = AcademicTrack.HSC,
            instructorName = "Prof. Mahbubul Alam",
            instructorTitle = "Department of Literature · Dhaka",
            feeBdt = 0,
            durationHours = 16,
            summary = "An editorial workshop bridging classical Bengali prose, poetry scansion, and structured academic English composition.",
            lessons = listOf(
                LessonItem(
                    id = "hum_m1",
                    moduleNumber = "CH-01",
                    title = "Chondo & Alankar in Modern Bangla Poetry",
                    durationMinutes = 20,
                    keyConcept = "Swarabritto, Matrabritto, and Aksharbritta meter identification",
                    formulaHighlight = "Swarabritto: 4-beat cadence | Aksharbritta: 8+6=14 payar",
                    readingBody = "Identifying Bengali prosody depends on counting closed (ruddho) vs open (mukto) syllables. In Aksharbritta, closed syllables count as 2 matras at word ends or mid-word depending on stress, creating the dignified cadence of Jibanananda Das and Rabindranath."
                ),
                LessonItem(
                    id = "hum_m2",
                    moduleNumber = "CH-02",
                    title = "Argumentative Synthesis & Precis Writing",
                    durationMinutes = 18,
                    keyConcept = "Distilling complex passages to one-third length without drift",
                    formulaHighlight = "Thesis Claim + Evidence Anchor + Counter-Qualification",
                    readingBody = "For Dhaka University admission written sections, avoid ornate filler. State your central claim in the opening clause, cite one concrete socio-historical detail, and maintain strict third-person objectivity."
                )
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "q_hum_1",
                    prompt = "Traditional Bangla Payar meter typically divides a 14-matra line into which pause structure?",
                    options = listOf("6 + 8", "8 + 6", "4 + 4 + 4", "5 + 5 + 4"),
                    correctIndex = 1,
                    explanation = "Classical Payar in Aksharbritta meter breaks into an 8 + 6 caesura."
                ),
                QuizQuestion(
                    id = "q_hum_2",
                    prompt = "What is the recommended length of an academic precis relative to the source passage?",
                    options = listOf("Roughly one-third", "Exactly the same length", "Three-quarters", "One single word"),
                    correctIndex = 0,
                    explanation = "A precis condenses the core argument cleanly to approximately one-third of the original word count."
                )
            )
        ),
        CourseBundle(
            id = "skill_kotlin_algorithms",
            title = "Applied CS: Algorithms & Mobile Systems",
            subtitle = "Graph Traversal, Dynamic Programming & Clean Architecture",
            discipline = Discipline.ICT,
            track = AcademicTrack.SKILL,
            instructorName = "Rafiqul Islam",
            instructorTitle = "Principal Systems Engineer · Dhaka Tech",
            feeBdt = 1800,
            durationHours = 32,
            summary = "Bridging university competitive programming with real-world software engineering patterns used across Bangladesh's tech industry.",
            lessons = listOf(
                LessonItem(
                    id = "skl_m1",
                    moduleNumber = "CH-01",
                    title = "BFS, Dijkstra & Shortest Path Modeling",
                    durationMinutes = 26,
                    keyConcept = "Choosing unweighted queue BFS vs min-heap Dijkstra",
                    formulaHighlight = "Dijkstra: O((V + E) log V) with non-negative weights",
                    readingBody = "Model Dhaka transit networks as weighted directed graphs. When all edges share unit cost, Breadth-First Search finds shortest paths in O(V + E). Introduce variable traffic weights and Dijkstra's priority queue becomes essential."
                ),
                LessonItem(
                    id = "skl_m2",
                    moduleNumber = "CH-02",
                    title = "State-Driven Dynamic Programming",
                    durationMinutes = 30,
                    keyConcept = "Transition equations and memoization tables",
                    formulaHighlight = "dp[i][w] = max(dp[i-1][w], val[i] + dp[i-1][w - wt[i]])",
                    readingBody = "Every DP problem becomes tractable once you define three things explicitly: the state parameters, the base cases, and the recurrence transition."
                )
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "q_skl_1",
                    prompt = "When can Dijkstra's algorithm fail to produce the shortest path?",
                    options = listOf("Disconnected graphs", "Negative edge weights", "Sparse graphs", "Undirected graphs"),
                    correctIndex = 1,
                    explanation = "Dijkstra assumes path costs never decrease when extending an edge, which fails with negative weights."
                ),
                QuizQuestion(
                    id = "q_skl_2",
                    prompt = "What is the time complexity of Breadth-First Search using an adjacency list?",
                    options = listOf("O(V²)", "O(V + E)", "O(V log V)", "O(E²)"),
                    correctIndex = 1,
                    explanation = "Each vertex and edge is inspected a constant number of times, yielding O(V + E)."
                )
            )
        )
    )

    fun fromCatalogCourse(course: CatalogCourse): CourseBundle {
        val disc = Discipline.fromCode(course.discipline)
        val trk = AcademicTrack.fromCode(course.track)
        val count = course.lessonCount.toInt().coerceIn(1, 12)
        val generatedLessons = (1..count).map { idx ->
            LessonItem(
                id = "${course.id}_m$idx",
                moduleNumber = "CH-${idx.toString().padStart(2, '0')}",
                title = if (idx == 1) "Foundations: ${course.subtitle}" else "Module $idx · Applied Seminar",
                durationMinutes = 20 + (idx * 2),
                keyConcept = "${course.title} — Core analytical framework for module $idx",
                formulaHighlight = "${trk.code} · ${disc.label} · Verified Curriculum Benchmark",
                readingBody = "${course.summary}\n\nThis module was curated live by ${course.instructorName} (${course.instructorTitle}) for the ${trk.label} track. Review the syllabus objectives, synthesize key definitions into your Study Desk margin notes, and validate mastery with the end-of-course assessment."
            )
        }
        val generatedQuiz = listOf(
            QuizQuestion(
                id = "${course.id}_q1",
                prompt = "Which academic track is '${course.title}' primarily calibrated for?",
                options = listOf(trk.label, "Primary Grade 1–5", "Vocational Plumbing", "Unstructured Hobby"),
                correctIndex = 0,
                explanation = "This curated seminar is calibrated specifically for ${trk.label}."
            ),
            QuizQuestion(
                id = "${course.id}_q2",
                prompt = "Which discipline anchors the core syllabus of '${course.title}'?",
                options = listOf(disc.label, "Astrology", "Medieval Latin", "Culinary Arts"),
                correctIndex = 0,
                explanation = "The course syllabus belongs to the ${disc.label} academic division."
            )
        )
        return CourseBundle(
            id = course.id,
            title = course.title,
            subtitle = course.subtitle,
            discipline = disc,
            track = trk,
            instructorName = course.instructorName,
            instructorTitle = course.instructorTitle,
            feeBdt = course.feeBdt.toInt(),
            durationHours = course.durationHours.toInt(),
            summary = course.summary,
            status = course.status,
            liveFromAdmin = true,
            lessons = generatedLessons,
            quiz = generatedQuiz
        )
    }
}
