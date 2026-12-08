# Terraform implementation placeholder: infra/terraform/variables.tf
variable "aws_region" {
  description = "AWS region."
  type        = string
  default     = "ap-south-1"
}

variable "project_name" {
  description = "Project name used for resource naming."
  type        = string
  default     = "asset-exchange"
}

variable "environment" {
  description = "Deployment environment."
  type        = string
  default     = "dev"

  validation {
    condition     = contains(["dev", "staging", "production"], var.environment)
    error_message = "Environment must be dev, staging, or production."
  }
}

variable "vpc_cidr" {
  description = "CIDR range for the application VPC."
  type        = string
  default     = "10.20.0.0/16"
}

variable "availability_zones" {
  description = "Availability zones used by the infrastructure."
  type        = list(string)
  default     = ["ap-south-1a", "ap-south-1b"]
}

variable "database_name" {
  description = "PostgreSQL database name."
  type        = string
  default     = "assetexchange"
}

variable "database_username" {
  description = "PostgreSQL administrator username."
  type        = string
  default     = "assetexchange"
}

variable "database_password" {
  description = "PostgreSQL administrator password."
  type        = string
  sensitive   = true
  default     = null
}

variable "database_instance_class" {
  description = "RDS instance class."
  type        = string
  default     = "db.t4g.micro"
}

variable "redis_node_type" {
  description = "ElastiCache Redis node type."
  type        = string
  default     = "cache.t4g.micro"
}

variable "kafka_instance_type" {
  description = "Kafka broker instance type."
  type        = string
  default     = "kafka.t3.small"
}

variable "kafka_broker_count" {
  description = "Number of Kafka brokers."
  type        = number
  default     = 2
}

variable "opensearch_instance_type" {
  description = "OpenSearch instance type."
  type        = string
  default     = "t3.small.search"
}

variable "opensearch_instance_count" {
  description = "Number of OpenSearch data nodes."
  type        = number
  default     = 1
}

variable "enable_database" {
  description = "Whether PostgreSQL infrastructure is enabled."
  type        = bool
  default     = true
}

variable "enable_redis" {
  description = "Whether Redis infrastructure is enabled."
  type        = bool
  default     = true
}

variable "enable_kafka" {
  description = "Whether Kafka infrastructure is enabled."
  type        = bool
  default     = true
}

variable "enable_opensearch" {
  description = "Whether OpenSearch infrastructure is enabled."
  type        = bool
  default     = true
}