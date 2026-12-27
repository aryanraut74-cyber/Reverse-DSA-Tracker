-- Starter Seed Data for DSA Reverse Tracker (Steps 1-6 only; Step 0 excluded)
-- Run manually against TiDB Cloud after schema.sql (spring.sql.init.mode=never)

INSERT IGNORE INTO roadmap_steps (step_number, title, track, question_count, description) VALUES
(1, 'Step 1: Dynamic Programming (Aditya Verma)', 'MAIN', 22, 'Core DP patterns: 0/1 Knapsack, Unbounded, LCS, MCM, DP on Trees'),
(2, 'Step 2: Binary Trees & BSTs (Striver)', 'MAIN', 22, 'Traversals, views, LCA, path sums, BST validation & iterators'),
(3, 'Step 3: Graph Series (Striver)', 'MAIN', 20, 'BFS/DFS, Topological Sort, Shortest Paths, MST, DSU'),
(4, 'Step 4: Optional DP Repair (Striver)', 'OPTIONAL', 19, 'Blank-editor diagnostic gate (3 questions) + 7 DP families'),
(5, 'Step 5: Arrays, Binary Search, Sliding Window & Strings', 'MAIN', 19, 'Two pointers, monotonic patterns, binary search on answer'),
(6, 'Step 6: Weekend Track — Remaining Topics', 'WEEKEND', 21, '8 ordered weekend topics: Hashing through Bit Manipulation');

-- Representative starter questions across Steps 1-6
INSERT IGNORE INTO questions (leetcode_number, title, step_number, track, topic_or_family, pattern, difficulty, weekend_target, lecture_range, is_diagnostic) VALUES
(70, 'Climbing Stairs', 1, 'MAIN', 'DP Intro', '1D Fibonacci DP', 'Easy', NULL, 'V1-V2', FALSE),
(416, 'Partition Equal Subset Sum', 4, 'OPTIONAL', '0/1 Knapsack', 'Subset Sum', 'Medium', NULL, 'DP 14-16', TRUE),
(322, 'Coin Change', 4, 'OPTIONAL', 'Unbounded Knapsack', 'Min Coins', 'Medium', NULL, 'DP 20-22', TRUE),
(1143, 'Longest Common Subsequence', 4, 'OPTIONAL', 'Two Words', 'LCS 2D Table', 'Medium', NULL, 'DP 25-27', TRUE),
(62, 'Unique Paths', 4, 'OPTIONAL', 'Grids', 'Grid DP', 'Medium', NULL, 'DP 8-12', FALSE),
(121, 'Best Time to Buy and Sell Stock', 4, 'OPTIONAL', 'Stocks', 'State Machine DP', 'Easy', NULL, 'DP 35-40', FALSE),
(124, 'Binary Tree Maximum Path Sum', 2, 'MAIN', 'DP on Trees', 'Max Path Sum', 'Hard', NULL, 'L23', FALSE),
(207, 'Course Schedule', 3, 'MAIN', 'Topological Sort', 'Kahn BFS Cycle Check', 'Medium', NULL, 'G-21', FALSE),
(560, 'Subarray Sum Equals K', 5, 'MAIN', 'Prefix Sum', 'Prefix + HashMap', 'Medium', NULL, 'A-12', FALSE),
(217, 'Contains Duplicate', 6, 'WEEKEND', '1. Hashing', 'HashSet Lookup', 'Easy', 'Weekend 1', 'H-1', FALSE),
(242, 'Valid Anagram', 6, 'WEEKEND', '1. Hashing', 'Frequency Array', 'Easy', 'Weekend 1', 'H-1', FALSE),
(49, 'Group Anagrams', 6, 'WEEKEND', '1. Hashing', 'Canonical Key Map', 'Medium', 'Weekend 1', 'H-1', FALSE),
(206, 'Reverse Linked List', 6, 'WEEKEND', '2. Linked List', 'Iterative 3-Pointer', 'Easy', 'Weekends 2-4', 'LL-1', FALSE),
(20, 'Valid Parentheses', 6, 'WEEKEND', '3. Stack & Queue', 'Monotonic Stack Match', 'Easy', 'Weekends 5-6', 'SQ-1', FALSE),
(215, 'Kth Largest Element in an Array', 6, 'WEEKEND', '4. Heap', 'Min-Heap Size K', 'Medium', 'Weekend 7', 'HP-1', FALSE);

-- Starter Playlists (Steps 1-6; 15 series total when fully seeded)
INSERT IGNORE INTO playlists (id, title, instructor, step_number, track, total_videos, active_videos, duration_label, setup_tag, setup_language) VALUES
(1, 'Dynamic Programming Playlist', 'Aditya Verma', 1, 'MAIN', 50, 49, '16.2 h', 'Skip #27 · Hold 46-50', 'BOTH'),
(2, 'Binary Trees and BSTs', 'Striver (take U forward)', 2, 'MAIN', 54, 54, '10.6 h', 'L2 C++ · L3 Java', 'BOTH'),
(3, 'Graph Series by Striver', 'Striver (take U forward)', 3, 'MAIN', 56, 56, '18.3 h', 'G-2 C++ · G-3 Java', 'BOTH'),
(4, 'DP Again — 7 Families', 'Striver (take U forward)', 4, 'OPTIONAL', 57, 57, '23.7 h', 'Diagnostic Gate First', 'BOTH'),
(5, 'Hashing', 'Striver (take U forward)', 6, 'WEEKEND', 1, 1, '60 min', 'Weekend 1', 'BOTH');

-- Starter Lectures for Playlist #1 (Aditya Verma DP)
INSERT IGNORE INTO playlist_lectures (playlist_id, lecture_number, title, status, completed) VALUES
(1, 1, 'DP Introduction & Knapsack', 'ACTIVE', TRUE),
(1, 2, '0/1 Knapsack Recursive', 'ACTIVE', TRUE),
(1, 3, '0/1 Knapsack Memoization', 'ACTIVE', TRUE),
(1, 4, '0/1 Knapsack Memoization Top-Down', 'ACTIVE', TRUE),
(1, 5, 'Subset Sum Problem Base', 'ACTIVE', TRUE),
(1, 8, 'Subset Sum Problem', 'ACTIVE', FALSE),
(1, 27, 'Private on YouTube', 'SKIP_PRIVATE', FALSE),
(1, 46, 'DP on Trees Intro', 'DEFER_AFTER_STEP2', FALSE),
(1, 49, 'Binary Tree Max Path Sum', 'DEFER_AFTER_STEP2', FALSE);
