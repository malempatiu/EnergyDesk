# Operators Page UI

## 1. Purpose and Scope

The Operators page is part of the EnergyDesk Participant Directory. It allows users to register network operators and browse the registered operator directory.

This specification describes the visible interface and user interactions based on the supplied Operators page design and the existing API documentation. It does not prescribe technologies or implementation architecture.

## 2. Page Structure and Navigation

### Application header

- Highlight **Operators** as the selected section.
- Show available record counts beside the relevant navigation labels when those counts are available.

### Participant Directory heading

- Page title: **Participant Directory**.
- Supporting text: “Register and manage gas network operators and shippers on the EnergyDesk platform”.
- Show the directory tabs **Shippers** and **Operators**. Highlight **Operators** as selected; selecting Shippers opens the Shippers directory.

### Main content layout

- On wide screens, use a two-column layout:
  - Left: operator registration form.
  - Right: registered operators table.
- Keep the registration card narrower than the directory table, matching the supplied design.
- On narrower screens, stack the registration form above the table. Keep table content readable; allow horizontal scrolling when all columns cannot fit.

## 3. Register New Operator

Show a card titled **Register New Operator**. Inside it, show the heading **Register Operator Company** and the supporting text “Add a certified network operator to the platform directory”.

### Form fields

All fields are required and have persistent labels and a visible required indicator.

| Field label | Input guidance shown in the design | User-entered information |
|---|---|---|
| Company Name | Required · 3–255 characters | Registered company name |
| Postal Address | Required · 5–255 characters | Operator's business/postal address |
| Contact Email | Required · email format | Operator contact email |
| Phone Number | Required · 3–16 characters | Operator contact phone number |

- Preserve entered values if validation fails so the user can correct the relevant field without re-entering the entire form.
- Show field-level validation messages next to the affected fields.
- Validate that required fields are filled and that the email has a valid email format before submission.
- Do not silently truncate user-entered values.

### Form actions

- **Register Operator** is the primary action. Submitting a valid form registers the operator.
- While submission is in progress, show a clear pending state and prevent accidental duplicate submissions.
- On successful registration, show a success message, clear the form, and refresh the registered operators list and displayed operator counts.
- **Clear Form** resets all form fields and any associated validation or submission messages.

### Informational message and errors

- Show an informational note below the fields explaining that duplicate email conflicts are checked when the form is submitted. The reference design includes the HTTP status code **409** in this note.
- For invalid input or a validation rejection, show a useful error message and associate it with the relevant field where possible.
- For a conflict response, show the server-provided reason in a visible form-level message. Do not assume every conflict is necessarily caused by the email address.
- For an unexpected registration failure, keep the entered values and show a recoverable error message.

## 4. Registered Operators

Show a card titled **Registered Operators**, with the total number of registered operators displayed beside the title.

### Directory information

- Show a short informational indicator stating that the displayed records are server-provided, unsorted, and paginated.
- Do not show sorting controls: the documented operator listing does not provide a sort option.
- Display the operator records in a table with these columns, in this order:
  1. Company Name
  2. Operator UUID
  3. Email
  4. Phone
  5. Address
  6. Registered Date
- Display the operator identifier as a readable UUID value. Long values may wrap onto multiple lines without obscuring the identifier.
- Display the registered date in a consistent, human-readable date format.
- Use the operator total returned with the directory results for the total count and pagination summary.

### Pagination

- Match the reference design by displaying five operators per page.
- Show the visible range and total, for example, “Showing 1–5 of 14 operators”.
- Provide previous, numbered-page, and next controls.
- Highlight the current page; disable Previous on the first page and Next on the last page.
- Update the table and range summary when the user changes page.
- The service uses zero-based page indexes. The supplied design also displays zero-based page labels (for example, Page 0 of 3 and buttons 0, 1, 2); retain this convention unless the product design is intentionally revised.

## 5. User-Visible States

- **Loading:** Show a loading indicator in the directory area while operator records are being retrieved.
- **Populated:** Show the table, total count, range summary, and pagination controls.
- **Empty directory:** Show a clear empty-state message in place of table rows; keep the registration form available.
- **Directory error:** Show a clear message if operators cannot be loaded and provide a way to retry.
- **Form validation error:** Keep entered values visible and identify the fields that need attention.
- **Submitting:** Indicate that registration is in progress and prevent repeated submission.
- **Registration success:** Confirm that the operator was registered and refresh the directory.
- **Registration conflict or failure:** Explain the issue in plain language and preserve the user's input so they can recover.

## 6. Explicitly Excluded from This Page

- Editing or deleting existing operator records; these actions are not supported by the documented endpoints and are out of scope for the MVP.
- User sign-in, account creation, profiles, or role management.
- Table sorting, search, or filtering controls.
- Bulk registration or bulk actions.
- Auction, network-point, and bid management actions; those belong to their respective sections of the application.

## 7. API and Design Alignment Notes

- Operator registration requires company name, address, email, and phone. The directory returns the operator's identifier, company and contact details, address, and registration date.
- The design displays stricter length guidance than the current API schema: the design shows 3–255 characters for Company Name, 5–255 for Postal Address, and 3–16 for Phone Number, while the API schema currently documents only a minimum length of 1 for those fields and does not specify the same maximums. Confirm whether the design limits are intended as additional frontend validation before implementation.
- The design's conflict note specifically mentions duplicate email. The documented operator registration response describes a conflict caused by conflicting information more generally. The UI should display the actual server-provided conflict explanation and avoid presenting email as the only possible cause.
- The directory endpoint returns paginated results without a sort option. The UI must not imply that the table is sorted or offer sorting controls.

## 8. References

- @context/designs/operators.png
- @context/brand.md
