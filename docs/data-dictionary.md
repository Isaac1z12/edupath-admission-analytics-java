# Data Dictionary

| Column | Type | Description |
| --- | --- | --- |
| `student_id` | String | Synthetic applicant identifier. |
| `region` | String | Applicant region group. |
| `major_track` | String | Intended graduate-study direction. |
| `gpa` | Double | Undergraduate GPA on a 4.0 scale. |
| `gre_quant` | Integer | GRE quantitative score. |
| `gre_verbal` | Integer | GRE verbal score. |
| `toefl` | Integer | TOEFL score. |
| `research_months` | Integer | Months of research experience. |
| `internship_months` | Integer | Months of internship or industry experience. |
| `publication_count` | Integer | Number of publications or accepted research outputs. |
| `project_score` | Double | Portfolio/project quality score from 0 to 100. |
| `recommendation_score` | Double | Recommendation quality score from 0 to 10. |
| `statement_score` | Double | Statement of purpose quality score from 0 to 10. |
| `target_rank` | Integer | Target program ranking, where smaller means more competitive. |
| `scholarship_k_usd` | Double | Scholarship amount in thousand USD. |
| `admitted` | Boolean | Admission result, encoded as 1 or 0. |
