# `forge` CLI — Milestone 1

The command-line front door for **Path B** (deploy code you wrote).

Planned commands:

```
forge deploy [./path]     # bundle source, POST /apps/{id}/deployments, stream logs
forge apps                # list your apps
forge logs <app>          # tail live logs
forge rollback <app>      # flip is_current to the prior deployment
```

In Milestone 1 this is a thin wrapper over the control-plane API (the same endpoints
the UI uses). Implementation language: Go or Node — decided at the start of M1.
