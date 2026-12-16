# Feature coverage and DSA map

| Feature | Current starter coverage |
|---|---|
| Patient records | Add/list with JSON persistence |
| Doctor records | Add/list |
| Appointments | Schedule/list; validates patient and doctor IDs |
| Medical records | Add dated notes |
| Bed/room management | Add, admit, discharge, list |
| Pharmacy/inventory | Add stock, dispense, list; prevents negative stock |
| Laboratory | Create order, complete result, list |
| Billing | Record payments |
| Analytics dashboard | Patient/doctor/appointment/bed/lab/revenue totals |
| CSV | Patient export |
| Backup | ZIP snapshot of JSON data |
| Login/roles | Demo role-based menu checks |
| Undo/redo | Reusable command-stack implementation and demo |
| Doctor-patient graph | Adjacency list with BFS/DFS |
| Emergency triage | PriorityQueue by severity and arrival order |

PDF and QR generation, staff attendance, robust CSV import, persistent graph storage, and fully wired
undo/redo are not included in this starter build yet. They are listed as future extensions rather than
claimed as completed functionality.

## Complexity
- HashMap lookup/insert: average O(1)
- PriorityQueue add/remove: O(log n), peek O(1)
- BFS/DFS adjacency list: O(V + E)
- ArrayList append: amortized O(1); linear search O(n)
- Stack/deque push/pop: O(1)
