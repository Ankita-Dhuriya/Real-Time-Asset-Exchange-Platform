# Terraform implementation placeholder: infra/terraform/modules/database/variables.tf
variable "project_name" {
  type = string
}

variable "environment" {
  type = string
}

variable "subnet_ids" {
  type = list(string)
}

variable "security_group_ids" {
  type = list(string)
}

variable "database_name" {
  type = string
}

variable "database_username" {
  type = string
}

variable "database_password" {
  type      = string
  sensitive = true
  default   = null
}

variable "instance_class" {
  type    = string
  default = "db.t4g.micro"
}

variable "enabled" {
  type    = bool
  default = true
}