# Methodology

## Dataset

The dataset represents synthetic graduate applicant profiles across multiple regions and major tracks. Each row contains academic indicators, experience indicators, narrative quality scores, target school rank, scholarship outcome, and final admission label.

## Pipeline

1. Read applicant records from CSV.
2. Convert structured records into numerical feature vectors.
3. Create a stratified 80/20 train-test split using the admission label.
4. Fit a standard scaler on training features only.
5. Train logistic regression on the training split to estimate admission probability.
6. Train linear regression on the training split to estimate scholarship amount.
7. Evaluate both models on the holdout test split.
8. Fit K-Means on standardized features to discover applicant personas.
9. Export Markdown and CSV reports.

## Models

### Logistic Regression

The binary classifier uses gradient descent with L2 regularization. It outputs a probability between 0 and 1 and is evaluated with accuracy, precision, recall, F1, ROC AUC, log loss, and a confusion matrix.

### Linear Regression

The scholarship model uses gradient descent with L2 regularization. It is evaluated with mean absolute error, root mean squared error, and R2.

### K-Means

K-Means groups applicants into configurable clusters. Cluster summaries include size, admission rate, average scholarship, average GPA, average research experience, project quality, target rank, and major distribution.

## Interpretation

All model weights are learned on standardized features, so the relative magnitude of a weight can be compared across variables. Positive admission weights increase predicted admission probability, while negative weights decrease it.

## Limitations

- The data is synthetic and does not represent any real university process.
- The sample size is intentionally small enough to inspect by hand.
- Admissions are human decisions with many qualitative factors that should not be reduced to a single model score.
- A production system would need privacy protection, bias audits, richer validation, and real longitudinal data governance.
