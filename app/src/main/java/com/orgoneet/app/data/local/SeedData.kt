package com.orgoneet.app.data.local

import com.orgoneet.app.util.SecurityUtils

object SeedData {

    const val DEMO_STUDENT_EMAIL = "student@orgoneet.in"
    const val DEMO_STUDENT_PASS = "student123"
    const val DEMO_ADMIN_EMAIL = "admin@orgoneet.in"
    const val DEMO_ADMIN_PASS = "admin123"

    suspend fun populateIfEmpty(db: AppDatabase) {
        if (db.chapterDao().countChapters() > 0 && db.userDao().countUsers() > 0) return

        val now = System.currentTimeMillis()
        val dayMs = 86_400_000L

        // 1. Seed Users (salted SHA-256)
        val studentSalt = SecurityUtils.generateSalt()
        val studentId = db.userDao().insert(
            UserEntity(
                name = "Aarav Sharma",
                email = DEMO_STUDENT_EMAIL,
                passwordHash = SecurityUtils.hashPassword(DEMO_STUDENT_PASS, studentSalt),
                salt = studentSalt,
                role = UserRoles.STUDENT,
                targetYear = "NEET 2027",
                isActive = true,
                createdAt = now - 14 * dayMs
            )
        )

        val adminSalt = SecurityUtils.generateSalt()
        db.userDao().insert(
            UserEntity(
                name = "Dr. Meera Iyer",
                email = DEMO_ADMIN_EMAIL,
                passwordHash = SecurityUtils.hashPassword(DEMO_ADMIN_PASS, adminSalt),
                salt = adminSalt,
                role = UserRoles.ADMIN,
                targetYear = "Faculty / Admin",
                isActive = true,
                createdAt = now - 30 * dayMs
            )
        )

        val peerSalt = SecurityUtils.generateSalt()
        val peerId = db.userDao().insert(
            UserEntity(
                name = "Diya Patel",
                email = "diya.patel@orgoneet.in",
                passwordHash = SecurityUtils.hashPassword("diya123", peerSalt),
                salt = peerSalt,
                role = UserRoles.STUDENT,
                targetYear = "NEET 2027",
                isActive = true,
                createdAt = now - 9 * dayMs
            )
        )

        // 2. Seed Chapters (Complete NEET Organic Syllabus)
        val c1 = db.chapterDao().insert(
            ChapterEntity(
                code = "ORG-01",
                title = "IUPAC Nomenclature & Classification",
                classLevel = 11,
                weightagePercent = 6,
                difficulty = "Foundation",
                summary = "Functional group priority, longest chain selection, polyfunctional compounds, spiro/bicyclo basics & common names frequently asked in NEET.",
                estimatedMinutes = 135,
                sortOrder = 1
            )
        )
        val c2 = db.chapterDao().insert(
            ChapterEntity(
                code = "ORG-02",
                title = "General Organic Chemistry (GOC)",
                classLevel = 11,
                weightagePercent = 18,
                difficulty = "High-Yield",
                summary = "Inductive, Resonance, Mesomeric, Hyperconjugation effects, aromaticity (Hückel's rule), stability of intermediates, acidity & basicity orders.",
                estimatedMinutes = 320,
                sortOrder = 2
            )
        )
        val c3 = db.chapterDao().insert(
            ChapterEntity(
                code = "ORG-03",
                title = "Isomerism (Structural & Stereo)",
                classLevel = 11,
                weightagePercent = 12,
                difficulty = "High-Yield",
                summary = "Chain, position, functional, metamerism, tautomerism, E/Z & cis-trans geometrical isomerism, R/S configuration, enantiomers, diastereomers & meso forms.",
                estimatedMinutes = 240,
                sortOrder = 3
            )
        )
        val c4 = db.chapterDao().insert(
            ChapterEntity(
                code = "ORG-04",
                title = "Hydrocarbons & Aromatic Chemistry",
                classLevel = 11,
                weightagePercent = 14,
                difficulty = "High-Yield",
                summary = "Alkanes (free-radical halogenation, conformations), Alkenes (electrophilic addition, ozonolysis), Alkynes (acidity, hydration) & Benzene EAS.",
                estimatedMinutes = 285,
                sortOrder = 4
            )
        )
        val c5 = db.chapterDao().insert(
            ChapterEntity(
                code = "ORG-05",
                title = "Haloalkanes & Haloarenes",
                classLevel = 12,
                weightagePercent = 10,
                difficulty = "Core",
                summary = "SN1 vs SN2 stereochemistry & rate laws, E1/E2 elimination (Saytzeff vs Hofmann), nucleophilic aromatic substitution & organometallic basics.",
                estimatedMinutes = 195,
                sortOrder = 5
            )
        )
        val c6 = db.chapterDao().insert(
            ChapterEntity(
                code = "ORG-06",
                title = "Alcohols, Phenols & Ethers",
                classLevel = 12,
                weightagePercent = 11,
                difficulty = "High-Yield",
                summary = "Preparation from carbonyls/alkenes, acidic strength of phenols, Lucas test, Kolbe's, Reimer-Tiemann, Williamson synthesis & HI cleavage of ethers.",
                estimatedMinutes = 220,
                sortOrder = 6
            )
        )
        val c7 = db.chapterDao().insert(
            ChapterEntity(
                code = "ORG-07",
                title = "Aldehydes, Ketones & Carboxylic Acids",
                classLevel = 12,
                weightagePercent = 14,
                difficulty = "High-Yield",
                summary = "Nucleophilic addition reactivity, Aldol & Cannizzaro mechanisms, Tollens'/Fehling's/Iodoform tests, reductions & carboxylic acid acidity.",
                estimatedMinutes = 270,
                sortOrder = 7
            )
        )
        val c8 = db.chapterDao().insert(
            ChapterEntity(
                code = "ORG-08",
                title = "Amines & Diazonium Salts",
                classLevel = 12,
                weightagePercent = 9,
                difficulty = "Core",
                summary = "Basicity in gas vs aqueous phase, Gabriel phthalimide, Hofmann bromamide, Carbylamine & Hinsberg tests, Sandmeyer & azo coupling reactions.",
                estimatedMinutes = 175,
                sortOrder = 8
            )
        )
        val c9 = db.chapterDao().insert(
            ChapterEntity(
                code = "ORG-09",
                title = "Biomolecules & Practical Organic Chem",
                classLevel = 12,
                weightagePercent = 6,
                difficulty = "Foundation",
                summary = "Glucose cyclic structures, mutarotation, amino acids & zwitterions, peptide bonds, DNA/RNA bases, Lassaigne's test & functional group detection.",
                estimatedMinutes = 145,
                sortOrder = 9
            )
        )

        // 3. Seed Lectures & Revision Notes PDFs
        val l1 = db.lectureDao().insert(
            LectureEntity(
                chapterId = c1,
                title = "Priority Table & Polyfunctional Naming",
                type = LectureTypes.VIDEO,
                durationMinutes = 38,
                videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
                notesContent = """
                    # Priority Order of Principal Functional Groups
                    1. -COOH (Carboxylic acid) > -SO₃H > -COOR (Ester) > -COCl (Acid halide) > -CONH₂ (Amide)
                    2. -CN (Nitrile) > -CHO (Aldehyde) > >C=O (Ketone) > -OH (Alcohol) > -SH > -NH₂ (Amine)
                    3. Double bond (=) and triple bond (≡) are secondary suffixes; halo (-X), nitro (-NO₂), alkoxy (-OR) are always prefixes.

                    # Golden Rules for NEET
                    • Select the longest carbon chain containing the principal functional group (PFG), even if another chain is longer.
                    • If a ring directly attaches to a PFG containing carbon (like -CHO, -COOH, -CN), use the suffix: carbaldehyde, carboxylic acid, carbonitrile.
                    • Lowest locant rule: Compare the first point of difference, NOT the sum of locants.
                    • For ties between -ene and -yne at symmetric positions, give the lower locant to the double bond (-ene).
                """.trimIndent(),
                keyTakeaways = "PFG > multiple bond > substituent • First point of difference beats sum rule • -ene gets priority over -yne on tie",
                sortOrder = 1
            )
        )
        val l2 = db.lectureDao().insert(
            LectureEntity(
                chapterId = c1,
                title = "IUPAC & Common Names Master Cheat Sheet",
                type = LectureTypes.PDF_NOTES,
                durationMinutes = 20,
                notesContent = """
                    # Must-Know NCERT Common Names
                    • Cumene: Isopropylbenzene
                    • Toluene: Methylbenzene
                    • Anisole: Methoxybenzene (Ph-O-CH₃)
                    • Phenetole: Ethoxybenzene
                    • Mesitylene: 1,3,5-Trimethylbenzene
                    • Catechol / Resorcinol / Quinol: 1,2- / 1,3- / 1,4-Dihydroxybenzene
                    • Salicylaldehyde: 2-Hydroxybenzaldehyde
                    • Salicylic acid: 2-Hydroxybenzoic acid
                    • Acrolein: Prop-2-enal (CH₂=CH-CHO)
                    • Crotonaldehyde: But-2-enal
                    • Oxalic, Malonic, Succinic, Glutaric, Adipic acids (OMSG A: 2, 3, 4, 5, 6 carbons)

                    # Exam Trap
                    Always check whether the carbon of -CHO, -CN, or -COOH is inside the parent chain count (e.g., propanal has 3 C, benzaldehyde ring + 1 C).
                """.trimIndent(),
                keyTakeaways = "Memorize OMSGA dicarboxylic series • Know catechol, resorcinol, quinol • Check ring-attached PFG suffixes",
                sortOrder = 2
            )
        )
        val l3 = db.lectureDao().insert(
            LectureEntity(
                chapterId = c2,
                title = "Electronic Effects: +I/-I, +M/-M & Hyperconjugation",
                type = LectureTypes.VIDEO,
                durationMinutes = 52,
                videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
                notesContent = """
                    # Hierarchy of Electronic Effects (General Rule)
                    Resonance (M) > Hyperconjugation (H) > Inductive (I)
                    EXCEPTION: Halogens (-F, -Cl, -Br, -I) — -I dominates over +M for overall electron withdrawal, yet +M controls ortho/para orientation in EAS!

                    # Key -I Strength Order
                    -NF₃⁺ > -NR₃⁺ > -NH₃⁺ > -NO₂ > -CN > -COOH > -F > -Cl > -Br > -I > -OH > -OCH₃ > -Ph

                    # Key +M Strength Order
                    -O⁻ > -NH₂ > -NHR > -NR₂ > -OH > -OR > -NHCOR > -OCOR > -Ph

                    # Hyperconjugation (No-Bond Resonance)
                    • Requires at least one α-H attached to an sp³ carbon adjacent to C⁺, C•, or C=C.
                    • More α-H = greater stability of carbocation, free radical, and alkene (lower heat of hydrogenation).
                """.trimIndent(),
                keyTakeaways = "M > H > I generally • Halogens: -I > +M (deactivating, o/p directing) • Count α-H accurately for stability",
                sortOrder = 1
            )
        )
        val l4 = db.lectureDao().insert(
            LectureEntity(
                chapterId = c2,
                title = "Aromaticity, Hückel's Rule & Carbocation Stability",
                type = LectureTypes.VIDEO,
                durationMinutes = 46,
                notesContent = """
                    # Criteria for Aromaticity
                    1. Cyclic
                    2. Planar (every ring atom sp² or capable of sp² hybridization)
                    3. Completely conjugated
                    4. (4n + 2) π electrons (2, 6, 10, 14...) → Aromatic
                    5. (4n) π electrons (4, 8, 12...) → Anti-aromatic (highly unstable at room temp)

                    # Classic NEET Examples
                    • Cyclopropenyl cation (2π): Aromatic
                    • Cyclopentadienyl anion (6π): Aromatic (CpH is unusually acidic, pKa ≈ 16)
                    • Tropylium cation C₇H₇⁺ (6π): Aromatic
                    • Pyrrole (6π, lone pair in ring p-orbital): Aromatic, weakly basic
                    • Pyridine (6π, lone pair in sp² orbital): Aromatic, much more basic than pyrrole!

                    # Extraordinary Carbocation Stability
                    Cyclopropylmethyl⁺ (dancing resonance) > Tropylium⁺ > Triphenylmethyl⁺ > Benzyl⁺ ≈ Allyl⁺ > 3° > 2° > 1°
                """.trimIndent(),
                keyTakeaways = "Pyridine lone pair is localized (basic) • Pyrrole lone pair is delocalized • Cp⁻ and tropylium⁺ are 6π aromatic",
                sortOrder = 2
            )
        )
        db.lectureDao().insert(
            LectureEntity(
                chapterId = c2,
                title = "Acidity & Basicity Orders (Ortho Effect & SIR)",
                type = LectureTypes.PDF_NOTES,
                durationMinutes = 25,
                notesContent = """
                    # Acidic Strength Mantra
                    Acidic strength ∝ Stability of conjugate base ∝ Electron-withdrawing groups (-M, -I)

                    # Ortho Effect (Benzoic Acids)
                    Almost ALL ortho-substituted benzoic acids (whether EWG or EDG like -CH₃, -OCH₃) are STRONGER acids than benzoic acid due to steric inhibition of resonance (SIR) forcing -COOH out of plane, reducing cross-conjugation.
                    • o-Nitrobenzoic > p-Nitrobenzoic > m-Nitrobenzoic > Benzoic acid
                    • o-Toluic > Benzoic > m-Toluic > p-Toluic

                    # Aqueous Basicity of Methyl vs Ethyl Amines
                    • Methyl (small group, solvation wins): 2° > 1° > 3° > NH₃
                    • Ethyl (bulkier, +I balances solvation): 2° > 3° > 1° > NH₃
                    • Gas phase (pure +I effect): 3° > 2° > 1° > NH₃
                """.trimIndent(),
                keyTakeaways = "213 for Me-amines • 231 for Et-amines • Gas phase 321 • Ortho effect boosts almost all benzoic acids",
                sortOrder = 3
            )
        )
        db.lectureDao().insert(
            LectureEntity(
                chapterId = c3,
                title = "Geometrical (E/Z) & Optical Isomerism (R/S)",
                type = LectureTypes.VIDEO,
                durationMinutes = 48,
                notesContent = """
                    # CIP Priority Rules (E/Z and R/S)
                    1. Higher atomic number of directly attached atom gets higher priority (I > Br > Cl > S > F > O > N > C > H).
                    2. On tie, move outward atom-by-atom comparing lists in decreasing atomic number.
                    3. Double/triple bonds count as bonded to 2 or 3 duplicate atoms.

                    # Enantiomers vs Diastereomers vs Meso
                    • Enantiomers: Non-superimposable mirror images (invert ALL chiral centers). Same BP/MP, opposite optical rotation.
                    • Diastereomers: Stereoisomers that are NOT mirror images (invert SOME, not all centers). Different physical properties!
                    • Meso compound: Has chiral centers BUT contains plane of symmetry (POS) or center of symmetry (COS) → optically inactive due to internal compensation.
                """.trimIndent(),
                keyTakeaways = "R/S: if priority 4 is on wedge, reverse answer • Meso = chiral centers + symmetry • Diastereomers differ in BP/MP",
                sortOrder = 1
            )
        )
        db.lectureDao().insert(
            LectureEntity(
                chapterId = c3,
                title = "Tautomerism & Enol Content Rules",
                type = LectureTypes.PDF_NOTES,
                durationMinutes = 22,
                notesContent = """
                    # Keto-Enol Tautomerism Essentials
                    • Requirement: At least one α-H adjacent to C=O (sp³ carbon).
                    • Enol content increases dramatically with:
                      1. Intramolecular H-bonding (e.g., acetylacetone ~76–80% enol in liquid)
                      2. Aromaticity (e.g., phenol exists ~100% as enol)
                      3. Conjugation with another C=O or aryl ring

                    # Trap Alert
                    • Benzaldehyde (Ph-CHO) & pivalaldehyde ((CH₃)₃C-CHO) have NO α-H → no enolization.
                    • D₂O exchange rapidly replaces all enolizable α-hydrogens (and active H on -OH, -NH, -SH).
                """.trimIndent(),
                keyTakeaways = "Aromaticity & 6-membered H-bond maximize enol % • No α-H = no tautomerism",
                sortOrder = 2
            )
        )
        db.lectureDao().insert(
            LectureEntity(
                chapterId = c4,
                title = "Alkenes: Addition, Markovnikov & Rearrangements",
                type = LectureTypes.VIDEO,
                durationMinutes = 44,
                notesContent = """
                    # Comparing Three Classic Hydration Methods
                    1. Acid-catalyzed hydration (H₂O / H⁺): Markovnikov, FORMS carbocation → Rearrangement possible!
                    2. Oxymercuration-Demercuration (Hg(OAc)₂, H₂O / NaBH₄): Markovnikov, NO rearrangement (cyclic mercurinium ion).
                    3. Hydroboration-Oxidation (BH₃·THF / H₂O₂, OH⁻): Anti-Markovnikov, syn-addition, NO rearrangement!

                    # Peroxide Effect (Kharasch)
                    • Works ONLY with HBr + peroxide (ROOR) via free radical mechanism → Anti-Markovnikov product.
                    • Does NOT work with HCl (strong H-Cl bond) or HI (endothermic radical propagation, I• dimerizes to I₂).
                """.trimIndent(),
                keyTakeaways = "OMDM = Mark (no rearr.) • HBO = Anti-Mark (syn) • Peroxide effect works ONLY for HBr",
                sortOrder = 1
            )
        )
        db.lectureDao().insert(
            LectureEntity(
                chapterId = c4,
                title = "Ozonolysis & Benzene Directing Effects",
                type = LectureTypes.PDF_NOTES,
                durationMinutes = 26,
                notesContent = """
                    # Reductive vs Oxidative Ozonolysis
                    • Reductive (O₃ followed by Zn/H₂O or Me₂S): Cleave C=C and put =O on each end → Aldehydes / Ketones.
                    • Oxidative (O₃ followed by H₂O₂): Aldehydes oxidize further to Carboxylic acids (Ketones stay unchanged).

                    # Benzene EAS Ring Activating vs Deactivating
                    • Activating (o/p directing): -OH, -OR, -NH₂, -NHCOR, -R (alkyl)
                    • Deactivating (o/p directing): -F, -Cl, -Br, -I
                    • Deactivating (m directing): -NO₂, -CN, -CHO, -COR, -COOH, -SO₃H
                    • Note: Friedel-Crafts fails on strongly deactivated rings (nitrobenzene) and on aniline (forms insoluble salt with AlCl₃).
                """.trimIndent(),
                keyTakeaways = "Zn/H₂O gives aldehydes • H₂O₂ gives acids • Friedel-Crafts fails with -NO₂ & -NH₂",
                sortOrder = 2
            )
        )
        db.lectureDao().insert(
            LectureEntity(
                chapterId = c5,
                title = "SN1 vs SN2: Kinetics, Solvent & Stereochemistry",
                type = LectureTypes.VIDEO,
                durationMinutes = 42,
                notesContent = """
                    # Side-by-Side Comparison
                    • Rate law: SN1 = k[R-X] (unimolecular) | SN2 = k[R-X][Nu⁻] (bimolecular)
                    • Substrate reactivity:
                      - SN1: Benzyl/Allyl > 3° > 2° > 1° > CH₃X
                      - SN2: CH₃X > 1° > 2° > 3° (steric hindrance!)
                    • Solvent:
                      - SN1: Polar protic (H₂O, MeOH, EtOH) stabilizes carbocation & leaving group
                      - SN2: Polar aprotic (DMSO, DMF, acetone, CH₃CN) leaves Nu⁻ naked
                    • Stereochemistry:
                      - SN1: Racemization (often slight excess of inversion due to ion-pair shielding)
                      - SN2: 100% Walden inversion (backside attack)
                    • Rearrangement: Possible in SN1 only.
                """.trimIndent(),
                keyTakeaways = "SN1 = 3°, polar protic, racemic, rearrangement • SN2 = 1°, polar aprotic, Walden inversion",
                sortOrder = 1
            )
        )
        db.lectureDao().insert(
            LectureEntity(
                chapterId = c5,
                title = "Elimination (E1/E2) & Haloarene Substitution",
                type = LectureTypes.PDF_NOTES,
                durationMinutes = 24,
                notesContent = """
                    # Saytzeff vs Hofmann Alkene
                    • Small base (EtO⁻, OH⁻): Saytzeff (more substituted alkene) major.
                    • Bulky base (t-BuOK) or poor leaving group (-F, -NR₃⁺): Hofmann (less substituted alkene) major.
                    • E2 requires anti-periplanar geometry between H and leaving group X.

                    # Why Haloarenes Resist SN Reactions
                    1. Partial double bond character of C-X due to resonance.
                    2. sp² hybridized carbon (shorter, stronger C-X bond).
                    3. Instability of phenyl cation.
                    4. Electron-rich π cloud repels incoming nucleophile.
                    • Exception: Dow's process (623 K, 300 atm) or electron-withdrawing -NO₂ at ortho/para positions (SNAr).
                """.trimIndent(),
                keyTakeaways = "t-BuOK gives Hofmann major • E2 = anti-periplanar • o/p -NO₂ accelerates SNAr",
                sortOrder = 2
            )
        )
        db.lectureDao().insert(
            LectureEntity(
                chapterId = c6,
                title = "Phenols, Reimer-Tiemann & Kolbe's Reactions",
                type = LectureTypes.VIDEO,
                durationMinutes = 40,
                notesContent = """
                    # High-Yield Phenol Reactions
                    • Reimer-Tiemann: Phenol + CHCl₃ + aq. NaOH → Salicylaldehyde (electrophile is dichlorocarbene :CCl₂). With CCl₄ → Salicylic acid.
                    • Kolbe's Reaction: Sodium phenoxide + CO₂ (400 K, 4–7 atm) → o-Hydroxybenzoic acid (Salicylic acid).
                    • Bromine test: Phenol + Br₂(aq) → White ppt of 2,4,6-tribromophenol.
                    • Phenol + Br₂ in CS₂ (low polarity, 273 K) → Monobromophenol (p-major).
                    • Neutral FeCl₃ test: Phenols & enols give violet/purple coloration.
                """.trimIndent(),
                keyTakeaways = "Reimer-Tiemann electrophile is :CCl₂ • Kolbe gives salicylic acid • Br₂/H₂O gives white ppt",
                sortOrder = 1
            )
        )
        db.lectureDao().insert(
            LectureEntity(
                chapterId = c6,
                title = "Williamson Synthesis & HI Cleavage of Ethers",
                type = LectureTypes.PDF_NOTES,
                durationMinutes = 20,
                notesContent = """
                    # Williamson Ether Synthesis (SN2)
                    • ALWAYS pair a 1°/methyl alkyl halide with the alkoxide (even if 3° alkoxide!).
                    • If you use a 3° alkyl halide + NaOR, E2 elimination dominates → alkene, NOT ether!
                    • Example: To make tert-butyl methyl ether, use (CH₃)₃C-O⁻Na⁺ + CH₃-Br.

                    # Cleavage of Unsymmetrical Ethers with HI
                    • Usually SN2: I⁻ attacks the LESS sterically hindered alkyl group → R_small-I + R_large-OH.
                    • EXCEPTION (SN1): If one group forms a very stable carbocation (3° like t-butyl, benzyl, allyl), I⁻ goes to the 3°/benzyl carbon → t-Bu-I + CH₃OH!
                    • Aryl alkyl ethers (anisole): Always give Phenol + R-I (C_aryl-O has partial double bond character).
                """.trimIndent(),
                keyTakeaways = "Williamson: use 1° R-X • HI + t-Bu-O-Me → t-Bu-I + MeOH (SN1) • Anisole + HI → Phenol + MeI",
                sortOrder = 2
            )
        )
        db.lectureDao().insert(
            LectureEntity(
                chapterId = c7,
                title = "Aldol Condensation vs Cannizzaro Reaction",
                type = LectureTypes.VIDEO,
                durationMinutes = 49,
                notesContent = """
                    # Aldol Condensation
                    • Requirement: At least one α-H.
                    • Reagents: Dilute NaOH / Ba(OH)₂ → β-hydroxy aldehyde/ketone (aldol) → heat → α,β-unsaturated carbonyl.
                    • Intramolecular aldol favors 5- and 6-membered rings.

                    # Cannizzaro Reaction (Disproportionation)
                    • Requirement: NO α-H (e.g., HCHO, Ph-CHO, (CH₃)₃C-CHO).
                    • Reagents: Conc. NaOH (50%), heat.
                    • Products: 1 molecule oxidized to carboxylate salt + 1 molecule reduced to alcohol.
                    • Crossed Cannizzaro with HCHO: Formate salt (oxidized HCHO) + alcohol of the other aldehyde (HCHO is more reactive toward OH⁻).
                """.trimIndent(),
                keyTakeaways = "α-H present = Aldol (dil. NaOH) • No α-H = Cannizzaro (conc. NaOH) • HCHO always gets oxidized in cross Cannizzaro",
                sortOrder = 1
            )
        )
        db.lectureDao().insert(
            LectureEntity(
                chapterId = c7,
                title = "Distinction Tests: Tollens', Fehling's & Iodoform",
                type = LectureTypes.PDF_NOTES,
                durationMinutes = 23,
                notesContent = """
                    # Quick Diagnostic Table
                    • Tollens' Reagent ([Ag(NH₃)₂]⁺): Silver mirror with ALL aldehydes (aliphatic + aromatic), formic acid (HCOOH), and α-hydroxy ketones. Ketones fail.
                    • Fehling's Solution (Cu²⁺/tartrate): Red ppt of Cu₂O with ALIPHATIC aldehydes & HCOOH. Aromatic aldehydes (Ph-CHO) DO NOT give Fehling's test!
                    • Iodoform Test (I₂ + NaOH): Yellow ppt of CHI₃ with methyl ketones (CH₃-CO-), acetaldehyde, ethanol, and 2-alkanols (CH₃-CH(OH)-R).
                    • 2,4-DNP Test: Yellow/orange ppt with ALL aldehydes and ketones.
                    • NaHCO₃ Test: Effervescence (CO₂) with carboxylic acids, picric acid, NOT simple phenols.
                """.trimIndent(),
                keyTakeaways = "Benzaldehyde: Tollens (+) / Fehling (-) • Formic acid reduces both • Ethanol & CH₃-CH(OH)-R give Iodoform (+)",
                sortOrder = 2
            )
        )
        db.lectureDao().insert(
            LectureEntity(
                chapterId = c8,
                title = "Amines Preparation, Basicity & Diazonium Chemistry",
                type = LectureTypes.VIDEO,
                durationMinutes = 43,
                notesContent = """
                    # Selective Preparation Methods
                    • Gabriel Phthalimide: Exclusively 1° aliphatic amines (fails for aniline — aryl halides resist SN2).
                    • Hofmann Bromamide (Br₂ + NaOH): Amide → 1° amine with ONE FEWER carbon (step-down reaction).

                    # Distinction Tests for 1°, 2°, 3° Amines
                    • Carbylamine Test (CHCl₃ + alc. KOH): Foul-smelling isocyanide with 1° amines ONLY (both aliphatic & aromatic).
                    • Hinsberg Test (PhSO₂Cl + aq. KOH):
                      - 1° amine → Sulfonamide soluble in KOH
                      - 2° amine → Sulfonamide insoluble in KOH
                      - 3° amine → Does not react

                    # Benzene Diazonium Chloride (0–5 °C)
                    Gateway to -Cl/-Br/-CN (Sandmeyer), -I (KI), -F (Balz-Schiemann), -H (H₃PO₂), -OH (warm H₂O), and Azo dyes (phenol/aniline coupling).
                """.trimIndent(),
                keyTakeaways = "Gabriel cannot make aniline • Hofmann loses 1 carbon • Hinsberg distinguishes 1°, 2°, 3° amines",
                sortOrder = 1
            )
        )
        db.lectureDao().insert(
            LectureEntity(
                chapterId = c9,
                title = "Biomolecules: Carbohydrates, Amino Acids & Lassaigne's Test",
                type = LectureTypes.VIDEO,
                durationMinutes = 37,
                notesContent = """
                    # Carbohydrates High-Yield Facts
                    • Reducing sugars: All monosaccharides + Maltose & Lactose (free hemiacetal/anomeric OH).
                    • Non-reducing sugar: Sucrose (α-1,2 glycosidic bond locks both anomeric carbons).
                    • Invert sugar: Hydrolysis of dextrorotatory sucrose (+66.5°) gives equimolar glucose (+52.5°) + fructose (-92.4°) → levorotatory mixture!
                    • Mutarotation: Equilibrium interconversion of α- and β-D-glucose via open chain ([α] = +52.5°).

                    # Proteins & Amino Acids
                    • Zwitterion exists at isoelectric point (pI).
                    • All natural amino acids except Glycine are optically active (L-configuration).
                    • Essential amino acids mnemonic: PVT TIM HALL.

                    # Lassaigne's Test (Qualitative Analysis)
                    • N → Prussian blue (Fe₄[Fe(CN)₆]₃)
                    • S → Violet with sodium nitroprusside
                    • N + S together → Blood red with FeCl₃ (Fe(SCN)²⁺)
                    • Halogens → AgCl (white), AgBr (pale yellow), AgI (yellow)
                """.trimIndent(),
                keyTakeaways = "Sucrose is non-reducing • Glycine is optically inactive • N+S gives blood red in Lassaigne's test",
                sortOrder = 1
            )
        )

        // 4. Seed 22 High-Yield Named Reactions & Reagent Flashcards
        val reactions = listOf(
            ReactionCardEntity(
                chapterId = c7,
                name = "Aldol Condensation",
                category = "Name Reaction",
                equation = "2 CH₃-CHO  →  CH₃-CH(OH)-CH₂-CHO  →  CH₃-CH=CH-CHO + H₂O",
                reagent = "Dil. NaOH (or Ba(OH)₂), then Δ",
                conditions = "Requires α-hydrogen",
                product = "β-hydroxy carbonyl → α,β-unsaturated carbonyl",
                mechanismHint = "Enolate carbanion attacks second carbonyl carbon (nucleophilic addition), followed by E1cb dehydration.",
                examTrap = "Benzaldehyde, HCHO, and pivalaldehyde lack α-H and cannot self-condense via Aldol.",
                difficulty = "Medium"
            ),
            ReactionCardEntity(
                chapterId = c7,
                name = "Cannizzaro Reaction",
                category = "Name Reaction",
                equation = "2 HCHO + Conc. NaOH  →  HCOONa + CH₃OH",
                reagent = "50% Conc. NaOH / KOH",
                conditions = "Heat; NO α-hydrogen",
                product = "Carboxylate salt + Alcohol (disproportionation)",
                mechanismHint = "OH⁻ adds to carbonyl, then slow rate-determining HYDRIDE shift to the second aldehyde.",
                examTrap = "In crossed Cannizzaro with HCHO, HCHO is always oxidized to formate salt.",
                difficulty = "Medium"
            ),
            ReactionCardEntity(
                chapterId = c6,
                name = "Reimer-Tiemann Reaction",
                category = "Name Reaction",
                equation = "Phenol + CHCl₃ + aq. NaOH  →  Salicylaldehyde (o-major)",
                reagent = "CHCl₃ / aq. NaOH (then H₃O⁺)",
                conditions = "340 K",
                product = "Salicylaldehyde (2-hydroxybenzaldehyde)",
                mechanismHint = "Intermediate electrophile is neutral dichlorocarbene (:CCl₂) generated from CHCl₃ + OH⁻.",
                examTrap = "Using CCl₄ instead of CHCl₃ gives salicylic acid directly!",
                difficulty = "Medium"
            ),
            ReactionCardEntity(
                chapterId = c6,
                name = "Kolbe's Reaction",
                category = "Name Reaction",
                equation = "Ph-O⁻Na⁺ + CO₂  →  o-HO-C₆H₄-COOH",
                reagent = "NaOH, CO₂, then H⁺",
                conditions = "400 K, 4–7 atm",
                product = "Salicylic acid (2-hydroxybenzoic acid)",
                mechanismHint = "Electrophilic substitution on phenoxide ring by weak electrophile CO₂.",
                examTrap = "Don't confuse Kolbe's carboxylation (phenols) with Kolbe's electrolysis (RCOONa → R-R alkane).",
                difficulty = "Easy"
            ),
            ReactionCardEntity(
                chapterId = c6,
                name = "Williamson Ether Synthesis",
                category = "Name Reaction",
                equation = "R-O⁻Na⁺ + R'-X  →  R-O-R' + NaX",
                reagent = "Sodium alkoxide + Alkyl halide",
                conditions = "SN2 mechanism",
                product = "Symmetrical or unsymmetrical ether",
                mechanismHint = "Alkoxide acts as nucleophile attacking less hindered carbon bearing halide.",
                examTrap = "Using 3° alkyl halide causes E2 elimination (alkene), NOT ether. Use 3° alkoxide + 1° halide instead!",
                difficulty = "Tricky"
            ),
            ReactionCardEntity(
                chapterId = c8,
                name = "Hofmann Bromamide Degradation",
                category = "Name Reaction",
                equation = "R-CONH₂ + Br₂ + 4 NaOH  →  R-NH₂ + Na₂CO₃ + 2 NaBr + 2 H₂O",
                reagent = "Br₂ + aqueous/ethanolic NaOH",
                conditions = "Step-down reaction",
                product = "1° Amine with ONE fewer carbon atom",
                mechanismHint = "Proceeds via nitrene/isocyanate intermediate with retention of configuration at migrating chiral carbon.",
                examTrap = "Notice total 4 moles NaOH consumed per mole of amide; chiral center migrates with retention.",
                difficulty = "Medium"
            ),
            ReactionCardEntity(
                chapterId = c8,
                name = "Gabriel Phthalimide Synthesis",
                category = "Name Reaction",
                equation = "Potassium phthalimide + R-X  →  (hydrazine/NaOH)  →  R-NH₂",
                reagent = "1. Ethanolic KOH  2. R-X  3. Aq. NaOH",
                conditions = "SN2 alkylation of imide anion",
                product = "Pure 1° aliphatic amine (free of 2°/3°)",
                mechanismHint = "Bulky phthalimide anion performs single SN2 displacement on 1° alkyl halide.",
                examTrap = "Cannot prepare aromatic primary amines like aniline because aryl halides resist SN2.",
                difficulty = "Easy"
            ),
            ReactionCardEntity(
                chapterId = c8,
                name = "Sandmeyer Reaction",
                category = "Name Reaction",
                equation = "Ph-N₂⁺Cl⁻ + CuCl/HCl  →  Ph-Cl + N₂↑",
                reagent = "CuCl/HCl, CuBr/HBr, or CuCN/KCN",
                conditions = "Warm diazonium salt",
                product = "Chlorobenzene, Bromobenzene, or Benzonitrile",
                mechanismHint = "Single-electron transfer radical pathway via copper(I) catalyst.",
                examTrap = "For Ph-I just warm with KI (no Cu salt needed). For Ph-F use HBF₄ + heat (Balz-Schiemann).",
                difficulty = "Easy"
            ),
            ReactionCardEntity(
                chapterId = c7,
                name = "Rosenmund Reduction",
                category = "Reduction",
                equation = "R-COCl + H₂  →  R-CHO + HCl",
                reagent = "H₂ / Pd-BaSO₄ (Lindlar-like poison)",
                conditions = "Boiling xylene, S/quinoline poison",
                product = "Aldehyde (stops before alcohol)",
                mechanismHint = "BaSO₄ poisons Pd catalyst just enough to prevent further reduction of aldehyde to 1° alcohol.",
                examTrap = "Formaldehyde (HCHO) cannot be prepared by Rosenmund because formyl chloride is unstable.",
                difficulty = "Easy"
            ),
            ReactionCardEntity(
                chapterId = c7,
                name = "Clemmensen vs Wolff-Kishner",
                category = "Reduction",
                equation = ">C=O  →  >CH₂ + H₂O",
                reagent = "Zn-Hg / conc. HCl (acidic)  |  N₂H₄ / KOH, glycol (basic)",
                conditions = "Choose based on acid/base sensitive groups",
                product = "Alkane (complete deoxygenation)",
                mechanismHint = "Both convert aldehyde/ketone carbonyl straight to -CH₂- / -CH₃.",
                examTrap = "If molecule has acid-sensitive -OH (dehydrates), use Wolff-Kishner. If base-sensitive (-Cl, ester), use Clemmensen!",
                difficulty = "Tricky"
            ),
            ReactionCardEntity(
                chapterId = c4,
                name = "Hydroboration-Oxidation (HBO)",
                category = "Reagent",
                equation = "CH₃-CH=CH₂  →  CH₃-CH₂-CH₂-OH",
                reagent = "1. BH₃·THF  2. H₂O₂ / OH⁻",
                conditions = "Syn-addition, concerted",
                product = "Anti-Markovnikov alcohol",
                mechanismHint = "B attaches to less sterically hindered carbon; H and OH add to the same face (syn).",
                examTrap = "No carbocation intermediate → ZERO skeletal rearrangement!",
                difficulty = "Medium"
            ),
            ReactionCardEntity(
                chapterId = c4,
                name = "Oxymercuration-Demercuration",
                category = "Reagent",
                equation = "R-CH=CH₂  →  R-CH(OH)-CH₃",
                reagent = "1. Hg(OAc)₂, H₂O/THF  2. NaBH₄, OH⁻",
                conditions = "Anti-addition in step 1",
                product = "Markovnikov alcohol",
                mechanismHint = "Cyclic mercurinium ion prevents carbocation shift while OH⁻ attacks more substituted carbon.",
                examTrap = "Favorite NEET trap: 3,3-dimethylbut-1-ene gives 3,3-dimethylbutan-2-ol (no rearrangement!).",
                difficulty = "Tricky"
            ),
            ReactionCardEntity(
                chapterId = c4,
                name = "Friedel-Crafts Alkylation / Acylation",
                category = "Name Reaction",
                equation = "PhH + R-COCl  →(anhyd. AlCl₃)→  Ph-CO-R",
                reagent = "R-Cl or R-COCl / anhydrous AlCl₃",
                conditions = "Lewis acid catalyst",
                product = "Alkylbenzene or Aryl ketone",
                mechanismHint = "Alkylation forms carbocation (can rearrange!); acylation forms resonance-stabilized acylium ion (no rearr.).",
                examTrap = "Fails on strongly deactivated rings (nitrobenzene) and on aniline (acid-base salt with AlCl₃).",
                difficulty = "Medium"
            ),
            ReactionCardEntity(
                chapterId = c6,
                name = "PCC vs KMnO₄ / Jones Oxidation",
                category = "Oxidation",
                equation = "R-CH₂OH  →(PCC)→  R-CHO  |  R-CH₂OH  →(Jones)→  R-COOH",
                reagent = "PCC (mild, anhydrous CH₂Cl₂) vs KMnO₄ / CrO₃-H₂SO₄",
                conditions = "Solvent controls over-oxidation",
                product = "Aldehyde (PCC) vs Carboxylic acid (strong)",
                mechanismHint = "Absence of water in PCC prevents hydrate formation, halting oxidation cleanly at aldehyde.",
                examTrap = "PCC does NOT affect double or triple bonds — selective oxidation of 1°/2° alcohols.",
                difficulty = "Easy"
            ),
            ReactionCardEntity(
                chapterId = c7,
                name = "LiAlH₄ vs NaBH₄ Selectivity",
                category = "Reduction",
                equation = "Esters/Acids: only LiAlH₄  |  Aldehydes/Ketones: both",
                reagent = "LiAlH₄ (dry ether)  vs  NaBH₄ (MeOH/EtOH)",
                conditions = "Hydride donor strength",
                product = "Alcohols (or amines from amides/nitriles with LiAlH₄)",
                mechanismHint = "LiAlH₄ is a far stronger hydride source than NaBH₄.",
                examTrap = "Neither LiAlH₄ nor NaBH₄ reduces isolated non-conjugated C=C bonds!",
                difficulty = "Medium"
            ),
            ReactionCardEntity(
                chapterId = c7,
                name = "DIBAL-H (Partial Reduction)",
                category = "Reduction",
                equation = "R-CN  →  R-CHO  |  R-COOR'  →  R-CHO",
                reagent = "1. DIBAL-H (-78 °C)  2. H₂O",
                conditions = "Low temperature, 1 eq.",
                product = "Aldehyde from nitrile or ester",
                mechanismHint = "Bulky aluminum hydride stalls at the tetrahedral hemiacetal/imine intermediate at low temperature.",
                examTrap = "Great for converting α,β-unsaturated esters directly to α,β-unsaturated aldehydes without touching C=C.",
                difficulty = "Medium"
            ),
            ReactionCardEntity(
                chapterId = c7,
                name = "Tollens' & Fehling's Test",
                category = "Distinction Test",
                equation = "R-CHO + 2[Ag(NH₃)₂]⁺ + 3OH⁻  →  R-COO⁻ + 2Ag↓ (mirror)",
                reagent = "Ammoniacal AgNO₃ vs Alk. CuSO₄ + Rochelle salt",
                conditions = "Gentle warming",
                product = "Silver mirror (Tollens) / Red Cu₂O ppt (Fehling)",
                mechanismHint = "Mild oxidants convert aldehydes to carboxylate ions.",
                examTrap = "Benzaldehyde gives Tollens' (+) but Fehling's (-). Formic acid gives BOTH positive!",
                difficulty = "Medium"
            ),
            ReactionCardEntity(
                chapterId = c7,
                name = "Iodoform Test",
                category = "Distinction Test",
                equation = "CH₃-CO-R + 3I₂ + 4NaOH  →  CHI₃↓ (yellow) + R-COONa",
                reagent = "I₂ + NaOH (or NaOI)",
                conditions = "Warm",
                product = "Yellow crystalline precipitate of CHI₃",
                mechanismHint = "Exhaustive α-iodination followed by cleavage of -CI₃ leaving group.",
                examTrap = "Ethanol and 2° alcohols with CH₃-CH(OH)- also test POSITIVE (oxidized first to CH₃-CO-).",
                difficulty = "Medium"
            ),
            ReactionCardEntity(
                chapterId = c6,
                name = "Lucas Test",
                category = "Distinction Test",
                equation = "R-OH + conc. HCl / ZnCl₂  →  R-Cl↓ (turbidity)",
                reagent = "Anhydrous ZnCl₂ + conc. HCl",
                conditions = "Room temperature",
                product = "White oily turbidity (insoluble alkyl chloride)",
                mechanismHint = "SN1 rate depends on carbocation stability: 3° > 2° > 1°.",
                examTrap = "3° = immediate turbidity • 2° = 5 min • 1° = no turbidity at room temp. Benzyl/allyl alcohols react instantly!",
                difficulty = "Easy"
            ),
            ReactionCardEntity(
                chapterId = c8,
                name = "Carbylamine (Isocyanide) Test",
                category = "Distinction Test",
                equation = "R-NH₂ + CHCl₃ + 3KOH  →  R-NC + 3KCl + 3H₂O",
                reagent = "CHCl₃ + alcoholic KOH, heat",
                conditions = "1° amines only",
                product = "Foul-smelling isocyanide (carbylamine)",
                mechanismHint = "Dichlorocarbene (:CCl₂) attacks the lone pair of the primary amine.",
                examTrap = "Both aliphatic AND aromatic 1° amines pass; 2° and 3° amines never react.",
                difficulty = "Easy"
            ),
            ReactionCardEntity(
                chapterId = c8,
                name = "Hinsberg Test",
                category = "Distinction Test",
                equation = "R-NH₂ + PhSO₂Cl  →  PhSO₂-NH-R (soluble in KOH)",
                reagent = "Benzenesulphonyl chloride (PhSO₂Cl) + aq. KOH",
                conditions = "Distinguishes 1°, 2°, 3° amines",
                product = "1° soluble • 2° insoluble • 3° no reaction",
                mechanismHint = "1° sulfonamide still has an acidic N-H proton dissolved by KOH; 2° sulfonamide lacks N-H.",
                examTrap = "Note: In modern labs p-toluenesulfonyl chloride (TsCl) is also used identically.",
                difficulty = "Easy"
            ),
            ReactionCardEntity(
                chapterId = c4,
                name = "Reductive Ozonolysis",
                category = "Oxidation",
                equation = "R₁R₂C=CR₃R₄  →(O₃, Zn/H₂O)→  R₁R₂C=O + O=CR₃R₄",
                reagent = "1. O₃  2. Zn / H₂O (or Me₂S)",
                conditions = "Low temp cleavage",
                product = "Aldehydes and/or Ketones",
                mechanismHint = "Molozonide rearranges to ozonide, cleaved reductively to prevent oxidation to acids.",
                examTrap = "Work backwards in NEET problems: merge two =O carbons back into a C=C double bond!",
                difficulty = "Easy"
            )
        )
        db.reactionCardDao().insertAll(reactions)

        // 5. Seed Announcements
        val announcements = listOf(
            AnnouncementEntity(
                title = "Welcome to OrgoNEET — Open Access Cohort",
                body = "All 9 NEET Organic Chemistry chapters, lecture notes, PDF sheets, and 22 high-yield reaction flashcards are live with full offline access. Payments are disabled for this cohort — focus purely on mastery!",
                priority = AnnouncementPriority.IMPORTANT,
                authorName = "Dr. Meera Iyer",
                isPinned = true,
                createdAt = now - 2 * dayMs
            ),
            AnnouncementEntity(
                title = "GOC & Isomerism Carry 30% of Organic Questions",
                body = "Before jumping into Class 12 chapters (Aldehydes, Amines, Phenols), finish ORG-02 and ORG-03 thoroughly. Revisit the Ortho Effect & Stability cheat sheet twice this week.",
                priority = AnnouncementPriority.EXAM_ALERT,
                authorName = "Dr. Meera Iyer",
                isPinned = true,
                createdAt = now - 1 * dayMs
            ),
            AnnouncementEntity(
                title = "New Reagent Deck Added: Distinction Tests",
                body = "We added fresh flashcards for Tollens', Fehling's, Iodoform, Lucas, Carbylamine, and Hinsberg tests with classic NEET exception traps.",
                priority = AnnouncementPriority.INFO,
                authorName = "Academic Team",
                isPinned = false,
                createdAt = now - 8 * 3_600_000L
            ),
            AnnouncementEntity(
                title = "Admin Tip: Custom Notes & Local PDF Uploads",
                body = "Admins can sign in with the Admin role to add new chapters, attach video URLs or local PDFs straight from device storage, edit reactions, and post live announcements.",
                priority = AnnouncementPriority.INFO,
                authorName = "System Notice",
                isPinned = false,
                createdAt = now - 3 * 3_600_000L
            )
        )
        db.announcementDao().insertAll(announcements)

        // 6. Seed realistic starter progress for Demo Student (so charts look alive)
        db.progressDao().upsertLessonProgress(
            LessonProgressEntity(userId = studentId, lectureId = l1, isCompleted = true, completedAt = now - 5 * dayMs)
        )
        db.progressDao().upsertLessonProgress(
            LessonProgressEntity(userId = studentId, lectureId = l2, isCompleted = true, completedAt = now - 4 * dayMs)
        )
        db.progressDao().upsertLessonProgress(
            LessonProgressEntity(userId = studentId, lectureId = l3, isCompleted = true, completedAt = now - 2 * dayMs)
        )
        db.progressDao().upsertLessonProgress(
            LessonProgressEntity(userId = peerId, lectureId = l1, isCompleted = true, completedAt = now - 3 * dayMs)
        )
        db.progressDao().upsertLessonProgress(
            LessonProgressEntity(userId = peerId, lectureId = l2, isCompleted = true, completedAt = now - 3 * dayMs)
        )
        db.progressDao().upsertLessonProgress(
            LessonProgressEntity(userId = peerId, lectureId = l3, isCompleted = true, completedAt = now - 2 * dayMs)
        )
        db.progressDao().upsertLessonProgress(
            LessonProgressEntity(userId = peerId, lectureId = l4, isCompleted = true, completedAt = now - 1 * dayMs)
        )

        db.progressDao().insertBookmark(
            BookmarkEntity(userId = studentId, itemType = BookmarkTypes.LECTURE, itemId = l4)
        )
        db.progressDao().insertBookmark(
            BookmarkEntity(userId = studentId, itemType = BookmarkTypes.REACTION, itemId = 1L)
        )
        db.progressDao().insertBookmark(
            BookmarkEntity(userId = studentId, itemType = BookmarkTypes.REACTION, itemId = 3L)
        )

        db.progressDao().upsertFlashcardProgress(
            FlashcardProgressEntity(userId = studentId, cardId = 1L, status = FlashcardStatus.MASTERED, reviewCount = 3)
        )
        db.progressDao().upsertFlashcardProgress(
            FlashcardProgressEntity(userId = studentId, cardId = 2L, status = FlashcardStatus.MASTERED, reviewCount = 2)
        )
        db.progressDao().upsertFlashcardProgress(
            FlashcardProgressEntity(userId = studentId, cardId = 3L, status = FlashcardStatus.LEARNING, reviewCount = 1)
        )
        db.progressDao().upsertFlashcardProgress(
            FlashcardProgressEntity(userId = peerId, cardId = 1L, status = FlashcardStatus.MASTERED, reviewCount = 4)
        )
        db.progressDao().upsertFlashcardProgress(
            FlashcardProgressEntity(userId = peerId, cardId = 4L, status = FlashcardStatus.MASTERED, reviewCount = 2)
        )
    }
}
