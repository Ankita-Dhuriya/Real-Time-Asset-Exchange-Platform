# Terraform implementation placeholder: infra/terraform/modules/network/variables.tf
variable "project_name" {
  description = "Project name."
  type        = string
}

variable "environment" {
  description = "Environment name."
  type        = string
}

variable "vpc_cidr" {
  description = "VPC CIDR."
  type        = string
}

variable "availability_zones" {
  description = "Availability zones."
  type        = list(string)
}