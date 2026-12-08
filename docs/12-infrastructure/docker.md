# Docker

# Docker and Containerization

## 1. Purpose

Define containerization standards for the Real-Time Asset Exchange platform.

Docker supports repeatable local development, integration testing, service
packaging, and deployment. Container images should be reproducible, secure,
small enough for efficient distribution, and configurable across environments.

## 2. Containerization Goals

The container setup should:

- Provide a consistent runtime environment.
- Separate application code from environment-specific configuration.
- Support local development and automated testing.
- Expose clear health-check behavior where appropriate.
- Avoid embedding credentials or secrets in images.
- Use predictable startup and shutdown behavior.
- Support controlled image versioning.
- Reduce unnecessary privileges and attack surface.

## 3. Service Images

Each independently deployed application should have an explicit image build
definition or a documented shared build strategy.

The build should define:

- Required build tools.
- Runtime dependencies.
- Application artifact location.
- Entrypoint or startup command.
- Runtime user.
- Exposed application port where relevant.
- Configuration mechanism.
- Health-check strategy where supported.
- Build arguments that are safe to expose.

Do not assume that every service uses the same runtime or build process.

## 4. Multi-Stage Builds

Use multi-stage builds when they reduce the runtime image size or separate
build dependencies from production dependencies.

A typical approach is:

1. Build the application in a builder stage.
2. Produce the required executable or package.
3. Copy only required runtime artifacts into the final stage.
4. Exclude source-control metadata, caches, compilers, and unnecessary files.

The final stage should contain only what the application requires to run.

## 5. Image Security

Follow these practices:

- Use trusted base images.
- Pin base-image versions according to the project's update policy.
- Scan images for known vulnerabilities.
- Avoid running as root when unnecessary.
- Remove build tools from the runtime image where practical.
- Do not include passwords, tokens, or private keys.
- Minimize installed packages.
- Keep base images and dependencies updated.
- Restrict writable filesystem access where feasible.
- Use image provenance and signing controls where supported.

A successful image build does not imply that the image is secure.

## 6. Configuration

Keep environment-specific settings outside the image.

Configuration may include:

- Database connection details.
- Kafka bootstrap servers.
- Redis endpoints.
- Search-service endpoints.
- Service ports.
- Logging levels.
- Feature flags.
- Timeout settings.

Use environment variables or the deployment platform's configuration
mechanism as appropriate.

Do not place real secrets in Dockerfiles, image layers, or committed
environment files.

## 7. Networking

Container networking should follow the intended service topology.

For local development:

- Place collaborating services on an appropriate network.
- Use service names or configured discovery mechanisms.
- Avoid assuming that `localhost` inside one container refers to another
  container.
- Publish only the ports required by host tools or external clients.

In deployed environments, network policies and routing rules should restrict
unnecessary access between components.

## 8. Persistent Data

Containers should generally be treated as replaceable.

Persist important data through designated storage services or volumes rather
than relying on a container's writable layer.

Development databases may use named volumes for convenience, but test setup
and cleanup must be explicit.

Production persistence, backup, and restoration should be handled through
the selected infrastructure platform and documented operational procedures.

## 9. Startup and Shutdown

Applications should:

- Validate mandatory configuration during startup.
- Fail clearly when required configuration is invalid.
- Expose appropriate readiness information.
- Handle termination signals.
- Stop accepting new work during graceful shutdown where supported.
- Complete or safely abandon in-flight processing.
- Close database and messaging clients cleanly.
- Avoid depending on process-local state for durable workflows.

The shutdown grace period should be compatible with the deployment platform
and application behavior.

## 10. Docker Compose and Local Development

If Docker Compose is used, define the intended local dependencies and startup
relationships.

A local stack may include:

- Application services.
- PostgreSQL.
- Kafka and its required supporting components.
- Redis.
- OpenSearch.
- Monitoring services where configured.

The actual list must match the repository's compose configuration.

Container startup order alone does not guarantee that a dependency is ready.
Use suitable health checks or application-level connection retries.

Document resource requirements and expected startup behavior for developers.

## 11. Image Versioning

Use immutable or traceable image references for deployed releases.

Recommended practices include:

- Build images in CI.
- Tag images using a version or commit identifier.
- Record the source revision associated with each image.
- Promote tested images between environments.
- Avoid rebuilding different artifacts under the same release identifier.
- Keep a documented rollback path.

## 12. Troubleshooting

Common issues include:

### Container exits immediately

Inspect startup logs, required configuration, process entrypoint, and exit code.

### Dependency connection fails

Verify network membership, service DNS, ports, credentials, and dependency
readiness.

### Application cannot access a file

Check image contents, mount configuration, runtime user, and filesystem
permissions.

### Container runs out of memory

Inspect memory usage, workload, runtime settings, and container limits.

### Changes do not appear

Verify the image tag, build context, rebuild process, and container recreation.

## 13. Validation Checklist

- [ ] Image builds reproducibly.
- [ ] Runtime image contains required artifacts only.
- [ ] No secrets are embedded in the image.
- [ ] The process runs with appropriate privileges.
- [ ] Configuration is supplied externally.
- [ ] Startup and shutdown behavior are tested.
- [ ] Dependency connectivity is validated.
- [ ] Health checks reflect application readiness.
- [ ] Vulnerability scanning is configured where required.
- [ ] Image versions are traceable to source revisions.
- [ ] Rollback uses a known, previously validated image.

## 14. Related Documentation

- `secrets-and-config.md`
- `../09-reliability/README.md`
- `../11-observability/observability-strategy.md`
- `../14-testing/testing-strategy.md`
- `../17-implementation/dependency-plan.md`

## 15. Implementation Status

Verify Dockerfiles, Compose definitions, build workflows, image scanning,
and deployment configuration against the repository.

Document optional or planned containerization features as such until their
configuration and behavior have been validated.