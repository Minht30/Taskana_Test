## ISP Manual Baseline

The ISP baseline tests were copied into `taskana-common`'s Maven test tree under `*IspTest` names so they can run without overwriting TASKANA's upstream tests.

Copied test files:

- `common/taskana-common/src/test/java/pro/taskana/common/internal/util/CollectionUtilIspTest.java`
- `common/taskana-common/src/test/java/pro/taskana/common/internal/util/EnumUtilIspTest.java`
- `common/taskana-common/src/test/java/pro/taskana/common/internal/workingtime/HolidayScheduleIspTest.java`
- `common/taskana-common/src/test/java/pro/taskana/common/internal/workingtime/WorkingDayCalculatorImplIspTest.java`
- `common/taskana-common/src/test/java/pro/taskana/common/internal/workingtime/WorkingTimeCalculatorImplIspTest.java`
- `common/taskana-common/src/test/java/pro/taskana/common/internal/workingtime/WorkingTimeScheduleIspTest.java`

Run from the repository root in PowerShell:

```powershell
$env:JAVA_HOME='C:\Program Files\Java\jdk-17'
.\mvnw.cmd --% -pl common/taskana-common -Dtest=*IspTest -Dcheckstyle.skip=true test
```

Run a single ISP test class:

```powershell
$env:JAVA_HOME='C:\Program Files\Java\jdk-17'
.\mvnw.cmd --% -pl common/taskana-common -Dtest=CollectionUtilIspTest -Dcheckstyle.skip=true test
```

Surefire reports are written to:

- `common/taskana-common/target/surefire-reports`

Note:

- Running without `-Dcheckstyle.skip=true` currently fails because the imported student test files do not yet satisfy TASKANA's Checkstyle rules.
