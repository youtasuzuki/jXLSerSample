# Summary
This is a sample application for the jXLSer module (https://marketplace.mendix.com/link/component/117034), a tool for generating Excel reports.
From the home screen, you can run tests using two sample forms and download the resulting files.
# Description
- The "Test Simple Form Merge" button merges data from the Employee, Department, Conditions, and ImageTest entities into the "resources/jxls/sample/simple_form_sample.xlsx" template and downloads the result.
- The "Test Complex Form Merge" button merges data from the Order, OrderLine, and LineDetail entities into the "resources/jxls/sample/complex_form_sample.xlsx" template and downloads the result.
- You can reset the test data for each entity using the "Reset All of Test Entity Data" button. This feature utilizes the MxDBUnit module’s test data loading functionality to import data—including associations—from an Excel file.
Additionally, you can try out the "TwoWaySQL Extension" feature: while viewing a microflow in Studio Pro, press `Ctrl+Shift+K` to open the associated template or test files. We encourage you to give it a try!
