variable "org" {
  description = "GitHub owner (user or organization)."
  type        = string
  default     = "VDHSN"
}

variable "apps" {
  description = "Apps that get a release-<app> environment."
  type        = set(string)
  default     = ["saff", "iris"]
}
