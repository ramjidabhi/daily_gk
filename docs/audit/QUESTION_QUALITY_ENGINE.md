# Question Quality Engine

1. **Mathematical Answer & Option Validation (`MathReasoningEngine` + `MathOptionBuilder`):**
   - All 40+ Maths & Reasoning templates compute answers programmatically using `LocalDate` as seed.
   - Verified across **1,000 consecutive days** in `MathReasoningEngineTest` for 4 unique non-blank options.
2. **Duplicate Detection (`pipeline/validator.py`):**
   - Similarity check (`similarity_threshold = 0.75`) rejects near-duplicate questions across batches and recent days.
3. **Exact Source Quote & Link Gate (`pipeline/validator.py` & `RemoteFeedParser.kt`):**
   - Every GK & Current Affairs item requires `source_url`, `source_name`, and `source_quote` (`min_quote_length = 15`), verified against the downloaded source text in Python and re-validated in `RemoteFeedParser.parseDay`.
4. **Blind Second-Call AI Solver (`pipeline/generator.py`):**
   - A second Gemini call solves each generated question without seeing `correct_index`; any disagreement is rejected.
5. **Option Bias Removal:**
   - `shuffle_question_options` permutes both Gujarati `options` and English `options_en` identically after validation.
6. **Honest Freshness Policy:**
   - `CurrentAffairsSelector` labels every item with its actual `questionDate` and never pretends cached/sample questions are newly published today.
