# Terraform implementation placeholder: infra/terraform/modules/kafka/variables.tf
variable "project_name" {
  type = string
}

variable "environment" {
  type = string
}

variable "subnet_ids" {
  type = list(string)
}

variable "security_group_id" {
  type = string
}

variable "instance_type" {
  type    = string
  default = "kafka.t3.small"
}

variable "broker_count" {
  type    = number
  default = 2
}

variable "enabled" {
  type    = bool
  default = true
}