# feature:analysis: drumul postărilor și detectarea derivei

- `ContentPipeline` primește postările de la serviciu, le clasifică, le salvează și reacționează imediat la semnalele grave. **Funcțional.**
- `SustainedDriftDetector` construiește tiparul de referință din primele zile și alertează doar la o schimbare susținută mai multe zile la rând. **De implementat.**
