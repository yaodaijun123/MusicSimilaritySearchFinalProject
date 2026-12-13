# Music Similarity Search and Genre Classification

**Author:** David Yao  
**Languages:** Kotlin and R

## 1. Project Overview

This project explores how audio features can be used to find similar songs and predict music genres.

I implemented Brute Force and K-d Tree in Kotlin to compare nearest-neighbor search accuracy and speed.

I also implemented K-Nearest Neighbors (KNN) for genre classification and explored how feature selection and Principal Component Analysis (PCA) affect model performance.

This project is also related to potential music search and classification applications at my own music technology company, Echorya.

## 2. Dataset

I used the Free Music Archive (FMA) Small dataset.

- 8,000 songs across eight equally represented genres.
- 6,400 training, 800 validation, and 800 test songs.
- 518 available precomputed audio features.
- I selected 145 features, including 140 MFCC features and five additional audio descriptors.

MFCC features describe timbre and the texture of sound. The other features describe brightness, frequency distribution, energy, and signal variation.

Data preprocessing, standardization, and PCA were completed in R.

## 3. Methodology

- **Brute Force:** Compares the query song with every training song and returns the K closest matches.
- **K-d Tree:** Organizes songs into different regions based on their feature values and skips branches that do not contain closer neighbors.
- **KNN:** Predicts the genre of a song based on the votes of its nearest neighbors.
- **PCA:** Combines original features into fewer dimensions while preserving much of the original variance.

Both search algorithms use squared Euclidean distance to maintain the closest neighbors.

PCA reduced 145 features to 30 principal components while retaining 79.04% of the original variance.

The final model uses 30 principal components and 41 nearest neighbors.

## 4. Results

### Validation accuracy with K = 15:

| Features | Validation Accuracy |
| --- | --- |
| 10 | 36.25% |
| 25 | 37.00% |
| 45 | 46.25% |
| 145 | 49.375% |

### Classification Accuracy

- **Benchmark:** 12.5%
- **Initial Model:** 26.375%
- **Final Model:** 40.5%

The final model achieved **50.625% validation accuracy** and **40.5% test accuracy**.

### Search Performance

Runtime comparison using 6,400 training songs:

| Configuration | Brute Force (ms) | K-d Tree (ms) | Speedup |
| --- | --- | --- | --- |
| 10D, K = 5 | 0.07947 | 0.02298 | 3.46x |
| 10D, K = 15 | 0.07840 | 0.03335 | 2.35x |
| 30D, K = 41 | 0.13695 | 0.12033 | 1.14x |

## 5. Project Structure

| File | Purpose |
| --- | --- |
| `Main.kt` | Main program |
| `MusicPoint.kt` | Song data structure |
| `MusicDataLoader.kt` | Dataset loading |
| `BruteForce.kt` | Brute Force search |
| `KDTree.kt` | K-d Tree implementation |
| `knn.kt` | Genre classification |
| `benchmark.kt` | Runtime comparison |
| `CorrectnessTest.kt` | Search correctness testing |
| `FeatureExperiment.kt` | Feature comparison |
| `ModelOptimization.kt` | Model selection |
| `FinalEvaluation.kt` | Final model evaluation |
| `data/` | Music datasets |

## 6. How to Run

1. Open the project in IntelliJ IDEA with Kotlin and JDK installed.
2. Make sure the processed datasets are in the `data` folder.
3. Open `Main.kt` and run the `main()` function from the project root.

To explore different parts of the project, call the following functions from `main()`:

- `runFeatureExperiment()` — Compare feature representations and runtime.
- `optimizeModels()` — Explore how different K values affect accuracy.
- `finalEvaluation()` — Evaluate the final model.

The processed datasets allow these experiments to run without downloading the original audio files.

## 7. Findings and Limitations

### Key Findings

- More audio features improved genre classification accuracy.
- PCA reduced the number of dimensions while maintaining, even improving accuracy.
- K-d Tree was much faster than Brute Force in the 10-dimensional model, but only slightly faster in the final model.

### Limitations

- The final test accuracy was only 40.5%.
- Some genres like pop and experimental were much harder to classify than others.
- The algorithms were only tested on one dataset.

### Future Work

- Include more features related to rhythm, harmony, and song structure.
- Test the algorithms on larger music datasets.
- Explore applications in music recommendation systems.

## 8. Deliverables

- Kotlin source code
- R preprocessing and PCA code
- Processed music datasets
- Final presentation slides and recording
- README
