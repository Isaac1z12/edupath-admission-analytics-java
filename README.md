# EduPath Admission Analytics

EduPath Admission Analytics is a pure Java data science project that studies graduate-school application profiles. It ingests applicant records, engineers features, trains interpretable models, segments students with clustering, and exports analysis reports that can be used in a portfolio or study-abroad consulting scenario.

The project is intentionally built without external machine-learning libraries. Core algorithms such as standardization, logistic regression, linear regression, K-Means, ROC AUC, and regression metrics are implemented in Java to show both data analysis thinking and engineering fundamentals.

## Why This Project Is Portfolio-Ready

- Connects data science with an international education domain: graduate admissions, scholarships, applicant positioning, and profile segmentation.
- Demonstrates end-to-end analytics: data ingestion, validation, exploratory analysis, supervised learning, unsupervised learning, evaluation, and reporting.
- Uses interpretable models so the results can be discussed in interviews instead of being treated as a black box.
- Runs directly in Eclipse as a Java application and also supports Maven/GitHub Actions CI.

## Features

- CSV parser for applicant profile data.
- Feature engineering over GPA, GRE, TOEFL, research, internships, projects, recommendations, statement quality, target school rank, and scholarships.
- Stratified 80/20 train-test split for credible model evaluation.
- Logistic regression for admission probability prediction.
- Linear regression for scholarship amount prediction.
- K-Means clustering for applicant persona discovery.
- Correlation-based feature ranking and model weight interpretation.
- Markdown and CSV output reports.
- Dependency-light design: Java 17 only.

## Project Structure

```text
edupath-admission-analytics-java/
  data/raw/admission_profiles.csv
  docs/
  scripts/run-eclipse-notes.md
  src/main/java/com/edupath/analytics/
    analysis/
    config/
    data/
    io/
    math/
    metrics/
    ml/
    Application.java
  src/test/java/com/edupath/analytics/SelfTest.java
  .github/workflows/java-ci.yml
  pom.xml
```

## Run in Eclipse

1. Open Eclipse.
2. Choose `File > Import > Existing Projects into Workspace`.
3. Select the folder `edupath-admission-analytics-java`.
4. Open `src/main/java/com/edupath/analytics/Application.java`.
5. Right-click and choose `Run As > Java Application`.

You can also use the included Eclipse launch configuration `EduPath Analytics.launch`.

Generated files will appear in `out/`:

- `admission_analytics_report.md`
- `feature_summary.csv`
- `predictions.csv`
- `cluster_summary.csv`

Optional program arguments:

```text
--input data/raw/admission_profiles.csv --output out --threshold 0.60 --clusters 4 --seed 42
```

## Run Self-Test in Eclipse

Open `src/test/java/com/edupath/analytics/SelfTest.java`, right-click, and choose `Run As > Java Application`.

You can also use the included Eclipse launch configuration `EduPath SelfTest.launch`.

## Run with Maven

```bash
mvn -q compile
mvn -q test-compile exec:java -Dexec.mainClass=com.edupath.analytics.SelfTest -Dexec.classpathScope=test
mvn -q exec:java
```

## Example Questions Answered

- Which applicant features are most correlated with admission outcomes?
- Which student profiles have the highest predicted admission probability?
- How do scholarship outcomes vary by major track?
- What applicant clusters exist, and how should each persona be interpreted?
- Which standardized features carry the largest model weights?

## Data Notice

The included dataset is synthetic and designed for educational use. It should not be used to make real admission decisions. The project focuses on reproducible analytics design, transparent assumptions, and responsible interpretation.

## Tech Stack

- Java 17
- Eclipse Java Project configuration
- Maven project metadata
- GitHub Actions CI

## License

MIT License
