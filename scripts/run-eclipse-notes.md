# Running in Eclipse

1. Open Eclipse.
2. Select `File > Import > Existing Projects into Workspace`.
3. Choose this folder: `edupath-admission-analytics-java`.
4. Keep the detected project selected and finish the import.
5. Open `src/main/java/com/edupath/analytics/Application.java`.
6. Right-click the file and choose `Run As > Java Application`.

The application reads `data/raw/admission_profiles.csv` and writes generated outputs to `out/`.

Useful run arguments:

```text
--input data/raw/admission_profiles.csv --output out --threshold 0.60 --clusters 4 --seed 42
```

Self-test:

Open `src/test/java/com/edupath/analytics/SelfTest.java`, then run it as a Java application.
