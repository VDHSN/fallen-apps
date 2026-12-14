# The repo was created by hand on GitHub; Terraform adopts it. LICENSE is committed, so no license_template.
import {
  to = github_repository.fallen_apps
  id = "fallen-apps"
}

resource "github_repository" "fallen_apps" {
  name        = "fallen-apps"
  description = "Anarchy in Android form"
  visibility  = "public"
  has_wiki    = false

  has_issues   = true
  has_projects = false

  allow_merge_commit     = false
  allow_squash_merge     = false
  allow_rebase_merge     = true
  allow_auto_merge       = true
  delete_branch_on_merge = true
}

resource "github_branch_default" "trunk" {
  repository = github_repository.fallen_apps.name
  branch     = "trunk"
}

resource "github_repository_ruleset" "trunk" {
  name        = "trunk"
  repository  = github_repository.fallen_apps.name
  target      = "branch"
  enforcement = "active"

  conditions {
    ref_name {
      include = ["~DEFAULT_BRANCH"]
      exclude = []
    }
  }

  rules {
    deletion                = true
    non_fast_forward        = true
    required_linear_history = true

    pull_request {}

    # Enable once the CI workflow exists (step 10):
    # required_status_checks {
    #   required_check {
    #     context = "ci-ok"
    #   }
    # }
  }
}

resource "github_repository_environment" "release" {
  for_each    = var.apps
  repository  = github_repository.fallen_apps.name
  environment = "release-${each.key}"

  deployment_branch_policy {
    protected_branches     = false
    custom_branch_policies = true
  }
}

resource "github_repository_environment_deployment_policy" "release_trunk" {
  for_each       = var.apps
  repository     = github_repository.fallen_apps.name
  environment    = github_repository_environment.release[each.key].environment
  branch_pattern = "trunk"
}
