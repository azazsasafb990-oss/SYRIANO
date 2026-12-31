SYRIANO — Tools and Sessions Management

1. Tool Management

- Each tool must have its own independent management system.
- Users can open multiple instances of the same tool.
- Each tool must support multiple independent sessions.
- Sessions must remain organized and identifiable.

2. Session Management

Every session must support:

- Creating a new session.
- Naming and organizing sessions.
- Saving session data.
- Resuming previous sessions.
- Closing sessions without losing saved data.
- Managing multiple sessions simultaneously.

3. Cross-Tool Project Integration

- Sessions from different tools can be connected inside one shared project.
- A project can contain multiple sessions from different tools.
- Users can transfer files and results between connected sessions.
- Users can continue working across different tools without losing context.

4. File and Data Exchange

- Support controlled file sharing between sessions.
- Support transferring tool outputs and results.
- Keep track of shared files and their sources.
- Prevent unauthorized access to project data.

5. Permissions and Security

- Users control which sessions can access shared files.
- Every transfer must follow clear permissions.
- Independent sessions must remain isolated unless explicitly connected.
- Sensitive data must be protected.

6. Persistence

- Saved sessions must remain available after closing the application.
- Users must be able to resume unfinished work.
- Project relationships and shared data must be preserved.

7. Development Rules

- Do not restrict sessions to one tool.
- Do not remove independent session functionality.
- Do not allow uncontrolled data sharing.
- Preserve all approved session-management decisions.
- Any change requires explicit user approval.

Status

Approved core requirements. Detailed implementation will be developed and tested in later stages.
