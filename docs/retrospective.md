# Team retrospective: Marquee and Final Cut

> **Draft for teammate review.** The team discussed the Marquee experience, but did not write or commit those retrospective notes before Final Cut began. This document was written afterward from that discussion and the team's recollections, so it is not a contemporaneous repository record. Please review and correct the recollections before committing it. Do not backdate it.

## What happened during Marquee

We planned to meet, but meetings were postponed repeatedly. We did not set clear deadlines or milestones, and we had no shared tracker showing deliverables, owners, and progress. As a result, coordination and follow-up were less predictable, and it was difficult to tell what was complete or blocked without asking teammates directly.

## What we changed for Final Cut

For Final Cut, we agreed on milestones and deliverables and tracked them in ClickUp. This gave the team a shared place to see the planned work and its status. We also divided ownership across repository/database, service, and HTTP/handler work, then rotated those layer responsibilities from the earlier project.

The main improvement was visibility: milestones and deliverables were written down rather than existing only in meeting plans or chat. That made it easier for teammates to check what remained and coordinate work across layers. The team should confirm whether ClickUp was kept up to date throughout the project and whether the agreed milestones were met on schedule before describing this as a complete improvement.

## What we learned

Planning a meeting is not enough if the meeting keeps moving. A project needs dates, clear owners, concrete deliverables, and a way to see progress between meetings. A shared tool helps only when the team updates it and raises blockers early.

We also learned that work across layers has dependencies. Repository, service, and HTTP changes need integration time, not only separate implementation time. Small changes and early review make it easier to find mismatches before the final verification run.

## Actions for the next project

- Set each milestone with an owner, due date, and observable acceptance criteria in ClickUp.
- Agree on a regular check-in. If a meeting must move, post an asynchronous status update with the blocker, owner, and next date.
- Record dependencies between layers and agree who will coordinate each cross-layer change.
- Hold the retrospective before starting the next project. Record the notes and agreed actions in the repository while the details are fresh.
- At the next retrospective, review whether these actions happened and what changed as a result.

