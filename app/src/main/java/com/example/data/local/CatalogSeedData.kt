package com.example.data.local

object CatalogSeedData {
    val exercises: List<ExerciseEntity> = listOf(
        // Strength
        ExerciseEntity("ex_goblet_squat", "Goblet Squat", "Strength", "Quads & Glutes", "Dumbbell / Kettlebell", "Beginner", "Hold a weight close to your chest, brace your core, sit hips between knees keeping heels flat, then drive smoothly upward.", 3, "10-12", 75),
        ExerciseEntity("ex_db_bench", "Dumbbell Floor Press", "Strength", "Chest & Triceps", "Dumbbells", "Beginner", "Lie on the floor with knees bent. Lower dumbbells with elbows at roughly 45 degrees until triceps touch lightly, then press up.", 3, "8-12", 75),
        ExerciseEntity("ex_db_row", "Single-Arm Dumbbell Row", "Strength", "Back & Biceps", "Dumbbells", "Beginner", "Support one hand on a sturdy bench or knee, maintain a neutral spine, pull the dumbbell toward your hip, and lower with control.", 3, "10 each", 60),
        ExerciseEntity("ex_rdl", "Dumbbell Romanian Deadlift", "Strength", "Hamstrings & Glutes", "Dumbbells", "Intermediate", "Keep soft knees and a flat back. Hinge hips backward lowering weights along your shins until a mild hamstring stretch, then stand tall.", 3, "10-12", 90),
        ExerciseEntity("ex_ohp", "Standing Overhead Press", "Strength", "Shoulders & Core", "Dumbbells", "Intermediate", "Squeeze glutes and abs to avoid arching the lower back. Press dumbbells straight overhead and lower slowly to shoulder height.", 3, "8-10", 75),
        ExerciseEntity("ex_split_squat", "Split Squat", "Strength", "Quads & Balance", "Bodyweight / Dumbbells", "Intermediate", "Take a staggered stance. Lower your rear knee straight down while keeping the front knee tracking over toes, then press up.", 3, "8-10 each", 75),
        // Bodyweight
        ExerciseEntity("ex_pushup", "Standard Push-Up", "Bodyweight", "Chest, Shoulders, Core", "Bodyweight", "Beginner", "Place hands slightly wider than shoulders, keep body in a straight line from head to heels, lower chest near floor, press back up.", 3, "8-15", 60),
        ExerciseEntity("ex_incline_pushup", "Incline Push-Up", "Bodyweight", "Chest & Triceps", "Wall / Bench", "Beginner", "Elevate hands on a sturdy bench or wall to build pressing strength cleanly while keeping your core braced.", 3, "10-15", 45),
        ExerciseEntity("ex_bw_squat", "Controlled Bodyweight Squat", "Bodyweight", "Legs & Glutes", "Bodyweight", "Beginner", "Feet shoulder-width apart. Lower smoothly over 2 seconds keeping chest proud and knees aligned, then rise.", 3, "12-20", 60),
        ExerciseEntity("ex_glute_bridge", "Glute Bridge", "Bodyweight", "Glutes & Posterior Chain", "Bodyweight", "Beginner", "Lie on your back with knees bent. Drive through heels to lift hips until shoulders, hips, and knees align. Pause 1 second.", 3, "12-15", 45),
        ExerciseEntity("ex_plank", "Forearm Plank", "Bodyweight", "Core Stability", "Bodyweight", "Beginner", "Elbows under shoulders, squeeze glutes and draw ribs down. Breathe steadily and stop before your lower back sags.", 3, "30-45s", 45),
        ExerciseEntity("ex_dead_bug", "Dead Bug", "Bodyweight", "Deep Core", "Bodyweight", "Beginner", "Lie supine pressing lower back gently to the floor. Extend opposite arm and leg slowly, return, and alternate sides.", 3, "8 each", 45),
        ExerciseEntity("ex_inverted_row", "Inverted Table / Bar Row", "Bodyweight", "Upper Back", "Pull-Up Bar / Rings", "Intermediate", "Grip securely beneath a waist-high bar, keep body straight, pull chest toward the bar squeezing shoulder blades together.", 3, "8-12", 75),
        ExerciseEntity("ex_reverse_lunge", "Reverse Lunge", "Bodyweight", "Quads & Glutes", "Bodyweight", "Beginner", "Step smoothly backward into a lunge with an upright torso, tap back knee lightly, and return through the front heel.", 3, "10 each", 60),
        // Cardio
        ExerciseEntity("ex_brisk_walk", "Brisk Outdoor Walk", "Cardio", "Aerobic Base", "None", "Beginner", "Walk at a purposeful pace where breathing rises but you can still speak in short sentences.", 1, "20-30 min", 30),
        ExerciseEntity("ex_jumping_jacks", "Low/Full Jumping Jacks", "Cardio", "Full Body Conditioning", "Bodyweight", "Beginner", "Move steadily with soft knees. Step side-to-side instead of jumping for a low-impact alternative.", 3, "40s", 40),
        ExerciseEntity("ex_shadow_box", "Rhythmic Shadow Boxing", "Cardio", "Cardio & Coordination", "Bodyweight", "Intermediate", "Maintain light footwork, alternate relaxed straight punches and slips while breathing rhythmically.", 3, "2 min", 45),
        ExerciseEntity("ex_step_ups", "Bench Step-Ups", "Cardio", "Legs & Heart Rate", "Sturdy Step", "Beginner", "Drive through the entire foot on the step, stand tall at the top, and step down softly alternating leads.", 3, "10 each", 45),
        ExerciseEntity("ex_mountain_climber", "Controlled Mountain Climbers", "Cardio", "Core & Cardio", "Bodyweight", "Intermediate", "From a solid plank, drive knees smoothly toward your chest without bouncing hips.", 3, "30s", 45),
        // Mobility
        ExerciseEntity("ex_cat_cow", "Cat-Cow Spinal Wave", "Mobility", "Spine & Posture", "Bodyweight", "Beginner", "On hands and knees, alternate gentle arching and rounding while syncing inhales and exhales.", 2, "10 cycles", 30),
        ExerciseEntity("ex_worlds_greatest", "World's Greatest Stretch", "Mobility", "Hips, T-Spine & Ankles", "Bodyweight", "Beginner", "Step into a deep lunge, drop inside elbow toward the floor, then rotate chest and reach hand skyward.", 2, "5 each", 30),
        ExerciseEntity("ex_90_90", "90/90 Hip Switches", "Mobility", "Hip Rotation", "Bodyweight", "Beginner", "Sit tall with knees bent at 90 degrees and rotate both knees smoothly side to side without rushing.", 2, "8 each", 30),
        ExerciseEntity("ex_thoracic_open", "Side-Lying Open Books", "Mobility", "Upper Back & Chest", "Bodyweight", "Beginner", "Lie on your side with knees stacked, sweep top arm across your body opening the chest toward the ceiling.", 2, "8 each", 30),
        ExerciseEntity("ex_wall_angel", "Wall Shoulder Slides", "Mobility", "Shoulders & Posture", "Wall", "Beginner", "Stand with upper back and head lightly against a wall; slide elbows and wrists slowly up and down pain-free.", 2, "10 reps", 30),
        // Flexibility
        ExerciseEntity("ex_hamstring_stretch", "Seated Hamstring Fold", "Flexibility", "Hamstrings", "Bodyweight", "Beginner", "Sit tall with one leg straight. Hinge gently from the hips until you feel a comfortable stretch—never bounce.", 2, "40s each", 20),
        ExerciseEntity("ex_hip_flexor", "Kneeling Hip Flexor Stretch", "Flexibility", "Hip Flexors", "Mat / Towel", "Beginner", "Half-kneeling, tuck your tailbone slightly under and gently shift forward until the front of the hip opens.", 2, "40s each", 20),
        ExerciseEntity("ex_doorway_chest", "Doorway Chest Opener", "Flexibility", "Chest & Anterior Shoulder", "Doorway", "Beginner", "Place forearm on frame at shoulder height and gently rotate torso away while breathing slowly.", 2, "35s each", 20),
        // Recovery
        ExerciseEntity("ex_box_breathing", "4-4-4-4 Box Breathing", "Recovery", "Nervous System", "None", "Beginner", "Inhale 4 seconds, hold 4, exhale 4, hold 4. Lowers training stress and promotes calm focus.", 1, "4 min", 0),
        ExerciseEntity("ex_childs_pose", "Child's Pose Decompression", "Recovery", "Lower Back & Hips", "Mat", "Beginner", "Sit hips gently back toward heels, walk hands forward, let forehead rest and take deep belly breaths.", 2, "60s", 15),
        ExerciseEntity("ex_legs_up", "Legs-Up-The-Wall Reset", "Recovery", "Circulation & Recovery", "Wall", "Beginner", "Rest supine with legs comfortably supported vertically against a wall for calm post-training recovery.", 1, "5 min", 0),
        // General Fitness
        ExerciseEntity("ex_farmer_carry", "Farmer Carry", "General", "Grip, Core & Posture", "Dumbbells", "Beginner", "Pick up moderate weights, keep shoulders level and tall, walk slowly with controlled short steps.", 3, "40s walk", 60),
        ExerciseEntity("ex_bird_dog", "Bird Dog", "General", "Core & Back Stability", "Bodyweight", "Beginner", "From hands and knees, reach opposite arm and leg straight out, pause 2 seconds without twisting hips.", 3, "8 each", 45)
    )

    val foods: List<FoodEntity> = listOf(
        FoodEntity("fd_oats", "Rolled Oats (cooked)", "Grains", "1 cup cooked (~234 g)", 155, 5.5, 27.0, 3.0),
        FoodEntity("fd_egg", "Boiled Eggs", "Protein", "2 large eggs", 155, 12.6, 1.1, 10.6),
        FoodEntity("fd_greek_yogurt", "Plain Greek Yogurt", "Dairy", "1 cup (~200 g)", 140, 19.0, 7.0, 4.0),
        FoodEntity("fd_banana", "Banana", "Fruit", "1 medium (~118 g)", 105, 1.3, 27.0, 0.4),
        FoodEntity("fd_apple", "Apple", "Fruit", "1 medium (~182 g)", 95, 0.5, 25.0, 0.3),
        FoodEntity("fd_chicken_breast", "Grilled Chicken Breast", "Protein", "120 g cooked", 198, 37.0, 0.0, 4.3),
        FoodEntity("fd_salmon", "Baked Salmon", "Protein", "120 g cooked", 250, 27.0, 0.0, 15.0),
        FoodEntity("fd_tofu", "Firm Tofu (pan-seared)", "Plant Protein", "150 g", 180, 18.0, 4.0, 10.0),
        FoodEntity("fd_lentils", "Cooked Lentils (Dal)", "Plant Protein", "1 cup (~198 g)", 230, 18.0, 40.0, 0.8),
        FoodEntity("fd_chickpeas", "Cooked Chickpeas", "Plant Protein", "1 cup (~164 g)", 269, 14.5, 45.0, 4.2),
        FoodEntity("fd_paneer", "Paneer (fresh cottage cheese)", "Dairy", "100 g", 265, 18.0, 3.0, 20.0),
        FoodEntity("fd_brown_rice", "Brown Rice (cooked)", "Grains", "1 cup (~195 g)", 216, 5.0, 45.0, 1.8),
        FoodEntity("fd_white_rice", "White Rice (cooked)", "Grains", "1 cup (~186 g)", 242, 4.4, 53.0, 0.4),
        FoodEntity("fd_roti", "Whole Wheat Roti / Chapati", "Grains", "2 medium (~80 g)", 220, 7.0, 42.0, 2.5),
        FoodEntity("fd_quinoa", "Cooked Quinoa", "Grains", "1 cup (~185 g)", 222, 8.1, 39.4, 3.6),
        FoodEntity("fd_sweet_potato", "Baked Sweet Potato", "Vegetables", "1 medium (~150 g)", 135, 3.0, 31.0, 0.2),
        FoodEntity("fd_broccoli", "Steamed Broccoli", "Vegetables", "1 cup (~156 g)", 55, 3.7, 11.2, 0.6),
        FoodEntity("fd_spinach", "Sautéed Spinach", "Vegetables", "1 cup cooked", 41, 5.3, 6.7, 0.5),
        FoodEntity("fd_mixed_salad", "Mixed Garden Salad", "Vegetables", "1 large bowl (~200 g)", 65, 2.5, 12.0, 1.0),
        FoodEntity("fd_avocado", "Avocado", "Healthy Fats", "1/2 medium (~75 g)", 120, 1.5, 6.4, 11.0),
        FoodEntity("fd_almonds", "Roasted Almonds", "Snacks", "1 small handful (28 g)", 164, 6.0, 6.1, 14.2),
        FoodEntity("fd_peanut_butter", "Peanut Butter", "Healthy Fats", "2 tbsp (~32 g)", 188, 8.0, 6.3, 16.0),
        FoodEntity("fd_milk", "Milk (low-fat / 2%)", "Dairy", "1 glass (240 ml)", 122, 8.0, 12.0, 4.8),
        FoodEntity("fd_curd", "Plain Curd / Yogurt", "Dairy", "1 bowl (200 g)", 120, 6.5, 9.0, 6.5),
        FoodEntity("fd_berries", "Mixed Berries", "Fruit", "1 cup (~145 g)", 70, 1.0, 17.0, 0.5),
        FoodEntity("fd_orange", "Orange", "Fruit", "1 medium (~131 g)", 62, 1.2, 15.4, 0.2),
        FoodEntity("fd_idli", "Steamed Idli", "Breakfast", "3 pieces", 174, 6.0, 36.0, 0.8),
        FoodEntity("fd_dosa", "Plain Dosa", "Breakfast", "1 medium dosa", 168, 4.0, 29.0, 4.0),
        FoodEntity("fd_poha", "Vegetable Poha", "Breakfast", "1 medium bowl (~180 g)", 240, 5.0, 42.0, 5.5),
        FoodEntity("fd_upma", "Rava Upma", "Breakfast", "1 bowl (~180 g)", 220, 5.5, 36.0, 6.0),
        FoodEntity("fd_black_beans", "Black Beans (cooked)", "Plant Protein", "1 cup (~172 g)", 227, 15.2, 40.8, 0.9),
        FoodEntity("fd_tuna", "Tuna (canned in water)", "Protein", "100 g drained", 116, 25.5, 0.0, 0.8),
        FoodEntity("fd_whole_bread", "Whole Grain Toast", "Grains", "2 slices (~60 g)", 160, 7.0, 28.0, 2.2),
        FoodEntity("fd_hummus", "Hummus", "Snacks", "3 tbsp (~45 g)", 80, 3.5, 6.5, 4.5),
        FoodEntity("fd_dark_choc", "Dark Chocolate (70%)", "Snacks", "20 g", 115, 1.6, 9.0, 8.5),
        FoodEntity("fd_protein_smoothie", "Fruit & Yogurt Smoothie", "Snacks", "1 tall glass (350 ml)", 240, 16.0, 34.0, 4.0)
    )
}
