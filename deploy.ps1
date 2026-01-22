# Docker build and deployment script for Movie Booking Application (Windows)

param(
    [Parameter(Position=0)]
    [ValidateSet("build", "push", "deploy", "help")]
    [string]$Command = "help",
    
    [Parameter()]
    [string]$ImageName = "movie-booking",
    
    [Parameter()]
    [string]$ImageTag = "latest",
    
    [Parameter()]
    [string]$Registry = "",
    
    [Parameter()]
    [string]$Namespace = "movie-booking",
    
    [Parameter()]
    [int]$Replicas = 3,
    
    [Parameter()]
    [string]$Dockerfile = ".\Dockerfile",
    
    [Parameter()]
    [string]$DockerContext = "."
)

# Color functions
function Write-Info {
    Write-Host "[INFO] $($args -join ' ')" -ForegroundColor Green
}

function Write-Warn {
    Write-Host "[WARN] $($args -join ' ')" -ForegroundColor Yellow
}

function Write-Error {
    Write-Host "[ERROR] $($args -join ' ')" -ForegroundColor Red
}

# Show help
function Show-Help {
    @"
Usage: .\deploy.ps1 [Command] [Options]

Commands:
  build       Build Docker image locally
  push        Push image to registry
  deploy      Deploy to Kubernetes
  help        Show this help message

Options:
  -ImageName      Docker image name (default: movie-booking)
  -ImageTag       Docker image tag (default: latest)
  -Registry       Docker registry URL (e.g., docker.io/username)
  -Namespace      Kubernetes namespace (default: movie-booking)
  -Replicas       Number of replicas (default: 3)

Examples:
  .\deploy.ps1 build
  .\deploy.ps1 build -ImageTag v1.0.0
  .\deploy.ps1 push -Registry docker.io/myusername
  .\deploy.ps1 deploy -Namespace production -Replicas 5

"@ | Write-Host
}

# Build Docker image
function Invoke-Build {
    Write-Info "Building Docker image: $ImageName`:$ImageTag"
    
    # Check if Dockerfile exists
    if (-not (Test-Path $Dockerfile)) {
        Write-Error "Dockerfile not found at $Dockerfile"
        exit 1
    }
    
    # Build image
    & docker build `
        -f $Dockerfile `
        -t "$ImageName`:$ImageTag" `
        $DockerContext
    
    if ($LASTEXITCODE -eq 0) {
        Write-Info "Docker image built successfully"
        & docker images | Select-String $ImageName
    } else {
        Write-Error "Docker build failed"
        exit 1
    }
}

# Push image to registry
function Invoke-Push {
    if ([string]::IsNullOrEmpty($Registry)) {
        Write-Error "Registry URL not provided. Use -Registry parameter"
        Show-Help
        exit 1
    }
    
    Write-Info "Pushing image to registry: $Registry"
    
    # Tag image with registry
    $FullImageName = "$Registry/$ImageName`:$ImageTag"
    & docker tag "$ImageName`:$ImageTag" $FullImageName
    
    Write-Info "Tagging as: $FullImageName"
    & docker push $FullImageName
    
    if ($LASTEXITCODE -eq 0) {
        Write-Info "Image pushed successfully"
    } else {
        Write-Error "Push failed"
        exit 1
    }
}

# Deploy to Kubernetes
function Invoke-Deploy {
    Write-Info "Deploying to Kubernetes"
    Write-Info "Namespace: $Namespace"
    Write-Info "Replicas: $Replicas"
    
    # Check if kubectl is installed
    $Kubectl = Get-Command kubectl -ErrorAction SilentlyContinue
    if (-not $Kubectl) {
        Write-Error "kubectl not found. Please install kubectl"
        exit 1
    }
    
    # Check cluster connectivity
    try {
        & kubectl cluster-info | Out-Null
    } catch {
        Write-Error "Cannot connect to Kubernetes cluster"
        exit 1
    }
    
    $CurrentContext = & kubectl config current-context
    Write-Info "Connected to cluster: $CurrentContext"
    
    # Create namespace if it doesn't exist
    Write-Info "Creating namespace: $Namespace"
    & kubectl create namespace $Namespace 2>$null
    if ($LASTEXITCODE -ne 0) {
        Write-Warn "Namespace already exists or creation failed"
    }
    
    # Check if kustomization exists
    if (-not (Test-Path "k8s\kustomization.yaml")) {
        Write-Error "k8s\kustomization.yaml not found"
        exit 1
    }
    
    # Deploy using kustomize
    Write-Info "Deploying resources..."
    & kubectl apply -k k8s/ | Out-Null
    
    # Verify deployment
    Write-Info "Waiting for deployment to be ready..."
    & kubectl rollout status deployment/movie-booking-app -n $Namespace --timeout=5m
    
    if ($LASTEXITCODE -eq 0) {
        Write-Info "Deployment successful!"
        Write-Info "Checking pod status..."
        & kubectl get pods -n $Namespace
        
        Write-Info "Service endpoints:"
        & kubectl get svc -n $Namespace
    } else {
        Write-Error "Deployment verification failed"
        exit 1
    }
}

# Main script logic
switch ($Command) {
    "build" {
        Invoke-Build
    }
    "push" {
        Invoke-Push
    }
    "deploy" {
        Invoke-Deploy
    }
    "help" {
        Show-Help
    }
    default {
        Write-Error "Unknown command: $Command"
        Show-Help
        exit 1
    }
}
