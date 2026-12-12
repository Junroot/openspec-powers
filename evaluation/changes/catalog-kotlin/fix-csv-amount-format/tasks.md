## 1. Plain CSV amounts

- [ ] 1.1 In `OrderCsvExporter#export`, write `order.amountWon` as plain digits; add a test in `OrderControllerTest` or a new CSV test that the `amount_won` cell is `1234000`
- [ ] 1.2 Run the existing tests to confirm summary and invoice responses are unchanged
