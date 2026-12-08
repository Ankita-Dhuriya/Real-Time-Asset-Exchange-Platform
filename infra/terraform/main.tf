# Terraform implementation placeholder: infra/terraform/main.tf
module "network" {
  source = "./modules/network"

  project_name       = var.project_name
  environment        = var.environment
  vpc_cidr           = var.vpc_cidr
  availability_zones = var.availability_zones
}

module "database" {
  source = "./modules/database"

  project_name         = var.project_name
  environment          = var.environment
  subnet_ids           = module.network.database_subnet_ids
  security_group_ids   = [module.network.database_security_group_id]
  database_name        = var.database_name
  database_username    = var.database_username
  database_password    = var.database_password
  instance_class       = var.database_instance_class
  enabled              = var.enable_database
}

module "redis" {
  source = "./modules/redis"

  project_name       = var.project_name
  environment        = var.environment
  subnet_ids         = module.network.database_subnet_ids
  security_group_ids = [module.network.redis_security_group_id]
  node_type          = var.redis_node_type
  enabled            = var.enable_redis
}

module "kafka" {
  source = "./modules/kafka"

  project_name       = var.project_name
  environment        = var.environment
  subnet_ids         = module.network.private_subnet_ids
  security_group_id  = module.network.kafka_security_group_id
  instance_type      = var.kafka_instance_type
  broker_count       = var.kafka_broker_count
  enabled            = var.enable_kafka
}

module "opensearch" {
  source = "./modules/opensearch"

  project_name       = var.project_name
  environment        = var.environment
  subnet_ids         = module.network.private_subnet_ids
  security_group_ids = [module.network.opensearch_security_group_id]
  instance_type      = var.opensearch_instance_type
  instance_count     = var.opensearch_instance_count
  enabled            = var.enable_opensearch
}