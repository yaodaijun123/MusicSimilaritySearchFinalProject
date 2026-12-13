library(readr)
library(dplyr)

# 1. File paths
data_path <- "C:/Users/yaoda/Desktop/Olin DSA/fma_metadata/fma_metadata"

# 2. Read the CSV files
features_raw <- read_csv(
  file.path(data_path, "features.csv"),
  col_names = FALSE,
  show_col_types = FALSE
)

tracks_raw <- read_csv(
  file.path(data_path, "tracks.csv"),
  col_names = FALSE,
  show_col_types = FALSE
)

# 3. Check dimensions and first rows
dim(features_raw)
dim(tracks_raw)

print(features_raw[1:6, 1:10])
print(tracks_raw[1:6, 1:10])



# 4. Fix multi-level headers

fix_headers <- function(df) {
  headers <- as.matrix(df[1:3, ])
  
  new_names <- apply(headers, 2, function(x) {
    x <- x[!is.na(x) & x != ""]
    paste(x, collapse = "_")
  })
  
  # Fix empty column names
  new_names[is.na(new_names) | new_names == ""] <- "unnamed"
  
  data <- df[-(1:3), ]
  colnames(data) <- make.unique(new_names)
  
  return(data)
}

features <- fix_headers(features_raw)
tracks <- fix_headers(tracks_raw)

# The first column in both files is Track ID
names(features)[1] <- "track_id"
names(tracks)[1] <- "track_id"

# Convert Track ID to numeric
features$track_id <- as.numeric(features$track_id)
tracks$track_id <- as.numeric(tracks$track_id)

# Check columns
print(names(features)[1:10])
print(names(tracks)[1:10])


# 5. Filter FMA Small dataset

tracks_small <- tracks %>%
  filter(set_subset == "small") %>%
  select(
    track_id,
    genre = track_genre_top,
    split = set_split
  )

# Check dataset
print(dim(tracks_small))
print(table(tracks_small$genre))
print(table(tracks_small$split))


# 6. Select audio features

# 5 MFCC features + 5 other audio features
selected_features <- c(
  paste0("mfcc_mean_", sprintf("%02d", 1:5)),
  "spectral_centroid_mean_01",
  "spectral_bandwidth_mean_01",
  "spectral_rolloff_mean_01",
  "rmse_mean_01",
  "zcr_mean_01"
)

# Check whether all columns exist
missing_features <- setdiff(
  selected_features,
  names(features)
)

print(missing_features)

if (length(missing_features) > 0) {
  stop("Some audio features are missing!")
}


# 7. Merge and clean data

# Select features and convert to numeric
features_small <- features %>%
  select(track_id, all_of(selected_features)) %>%
  mutate(across(all_of(selected_features), as.numeric))

# Join tracks and audio features
music_data <- tracks_small %>%
  inner_join(features_small, by = "track_id") %>%
  filter(
    !is.na(genre),
    genre != "",
    if_all(all_of(selected_features), is.finite)
  )

# Check final dataset
print(dim(music_data))
print(table(music_data$genre))
print(table(music_data$split))
print(head(music_data))

# Check for duplicate Track IDs
print(sum(duplicated(music_data$track_id)))


# 8. Export cleaned dataset

output_path <- "C:/Users/yaoda/Desktop/Olin DSA/music_clean.csv"

write_csv(music_data, output_path)

cat("\nData cleaning completed!\n")
cat("Total songs:", nrow(music_data), "\n")
cat("Total audio features:", length(selected_features), "\n")
cat("Saved to:", output_path, "\n")



# 9. Test music similarity in R

# Use the 10 selected audio features
X <- as.matrix(music_data[, selected_features])

# Normalize features using training data only
train_rows <- music_data$split == "training"

train_mean <- colMeans(X[train_rows, , drop = FALSE])
train_sd <- apply(X[train_rows, , drop = FALSE], 2, sd)

# Avoid division by zero
train_sd[is.na(train_sd) | train_sd == 0] <- 1

X_scaled <- sweep(X, 2, train_mean, "-")
X_scaled <- sweep(X_scaled, 2, train_sd, "/")

# Select one song from the test set
test_rows <- which(music_data$split == "test")
query_index <- test_rows[1]

# Compare it with training songs
train_indices <- which(train_rows)

query <- X_scaled[query_index, ]

distances <- rowSums(
  sweep(X_scaled[train_indices, , drop = FALSE],
        2, query, "-")^2
)

# Find Top 5 nearest songs
top5 <- train_indices[order(distances)[1:5]]

# Show results
cat("Query song:\n")
print(music_data[query_index, c("track_id", "genre")])

cat("\nTop 5 similar songs:\n")
print(music_data[top5, c("track_id", "genre")])



# 10. Export normalized features

music_scaled <- music_data

music_scaled[, selected_features] <- as.data.frame(X_scaled)

write_csv(
  music_scaled,
  "C:/Users/yaoda/Desktop/Olin DSA/music_normalized.csv"
)

cat("Normalized dataset exported!\n")

table(music_data$genre, music_data$split)

# Find the most common genre in training
training_counts <- table(
  music_data$genre[music_data$split == "training"]
)

majority_genre <- names(which.max(training_counts))

# Calculate majority class baseline
validation_genres <- music_data$genre[
  music_data$split == "validation"
]

test_genres <- music_data$genre[
  music_data$split == "test"
]

print(majority_genre)

print(mean(validation_genres == majority_genre) * 100)

print(mean(test_genres == majority_genre) * 100)

feature_names <- names(features)[-1]

feature_categories <- sub("_.*$", "", feature_names)

table(feature_categories)

grep("^mfcc_", names(features), value = TRUE)


other_features <- c(
  "spectral_centroid_mean_01",
  "spectral_bandwidth_mean_01",
  "spectral_rolloff_mean_01",
  "rmse_mean_01",
  "zcr_mean_01"
)

mfcc_mean <- grep(
  "^mfcc_mean_",
  names(features),
  value = TRUE
)

mfcc_std <- grep(
  "^mfcc_std_",
  names(features),
  value = TRUE
)

mfcc_all <- grep(
  "^mfcc_",
  names(features),
  value = TRUE
)

feature_sets <- list(
  
  M1_10 = c(
    mfcc_mean[1:5],
    other_features
  ),
  
  M2_25 = c(
    mfcc_mean,
    other_features
  ),
  
  M3_45 = c(
    mfcc_mean,
    mfcc_std,
    other_features
  ),
  
  M4_145 = c(
    mfcc_all,
    other_features
  )
)

sapply(feature_sets, length)

library(dplyr)
library(readr)

output_dir <- "C:/Users/yaoda/Desktop/Olin DSA"

prepare_feature_data <- function(cols, model_name) {
  
  # Check feature names
  stopifnot(all(cols %in% names(features)))
  
  # Select audio features
  selected <- features %>%
    select(track_id, all_of(cols)) %>%
    mutate(across(all_of(cols), as.numeric))
  
  # Keep the original songs and splits
  dataset <- music_data %>%
    select(track_id, genre, split) %>%
    left_join(selected, by = "track_id")
  
  # Check data quality
  stopifnot(nrow(dataset) == 8000)
  stopifnot(!anyDuplicated(dataset$track_id))
  
  X <- as.matrix(dataset[, cols])
  
  if (any(!is.finite(X))) {
    stop(paste(model_name, "contains invalid values"))
  }
  
  # Normalize using training data only
  train_rows <- dataset$split == "training"
  
  train_mean <- colMeans(
    X[train_rows, , drop = FALSE]
  )
  
  train_sd <- apply(
    X[train_rows, , drop = FALSE],
    2,
    sd
  )
  
  train_sd[is.na(train_sd) | train_sd == 0] <- 1
  
  X_scaled <- sweep(X, 2, train_mean, "-")
  X_scaled <- sweep(X_scaled, 2, train_sd, "/")
  
  dataset[, cols] <- as.data.frame(X_scaled)
  
  # Export CSV
  output_path <- file.path(
    output_dir,
    paste0("music_", model_name, ".csv")
  )
  
  write_csv(dataset, output_path)
  
  cat("\nModel:", model_name)
  cat("\nSongs:", nrow(dataset))
  cat("\nFeatures:", length(cols))
  cat("\nSaved to:", output_path, "\n")
  
  return(dataset)
}

feature_datasets <- list()

for (model in names(feature_sets)) {
  
  feature_datasets[[model]] <- prepare_feature_data(
    feature_sets[[model]],
    model
  )
}


library(readr)
library(dplyr)

output_dir <- "C:/Users/yaoda/Desktop/Olin DSA"

pca_data <- read_csv(
  file.path(output_dir, "music_M4_145.csv"),
  show_col_types = FALSE
)

X <- as.matrix(pca_data[, -(1:3)])

train_rows <- pca_data$split == "training"

# Fit PCA using training data only
pca_model <- prcomp(
  X[train_rows, , drop = FALSE],
  center = TRUE,
  scale. = FALSE
)

# Explained variance
explained_variance <-
  pca_model$sdev^2 / sum(pca_model$sdev^2)

cumulative_variance <- cumsum(explained_variance)

components <- c(10, 20, 30, 50)

data.frame(
  Components = components,
  ExplainedVariance = cumulative_variance[components] * 100
)

plot(
  cumulative_variance * 100,
  type = "l",
  lwd = 2,
  xlab = "Number of Principal Components",
  ylab = "Cumulative Explained Variance (%)",
  main = "PCA Explained Variance"
)

abline(h = 90, lty = 2)
abline(h = 95, lty = 2)
which(cumulative_variance >= 0.90)[1]

which(cumulative_variance >= 0.95)[1]

# Transform all songs using the training PCA model
X_pca <- predict(pca_model, newdata = X)

components <- c(10, 20, 30, 50)

for (n in components) {
  
  # Select principal components
  reduced_features <- as.data.frame(
    X_pca[, 1:n, drop = FALSE]
  )
  
  colnames(reduced_features) <- paste0(
    "PC", 1:n
  )
  
  # Keep original track ID, genre and split
  dataset <- bind_cols(
    pca_data %>% select(track_id, genre, split),
    reduced_features
  )
  
  # Export CSV
  output_path <- file.path(
    output_dir,
    paste0("music_PCA_", n, ".csv")
  )
  
  write_csv(dataset, output_path)
  
  cat("\nModel: PCA", n)
  cat("\nSongs:", nrow(dataset))
  cat("\nDimensions:", n)
  cat("\nExplained Variance:",
      cumulative_variance[n] * 100, "%")
  cat("\nSaved to:", output_path, "\n")
}
