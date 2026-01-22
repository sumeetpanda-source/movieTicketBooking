#!/bin/bash
# Docker build and deployment script for Movie Booking Application

set -e

# Color codes
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Configuration
IMAGE_NAME="${IMAGE_NAME:-movie-booking}"
IMAGE_TAG="${IMAGE_TAG:-latest}"
REGISTRY="${REGISTRY:-}"
DOCKERFILE="${DOCKERFILE:-./Dockerfile}"
DOCKER_CONTEXT="${DOCKER_CONTEXT:-.}"

# Function to print colored output
print_info() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

print_warn() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# Function to show usage
usage() {
    cat << EOF
Usage: $0 [COMMAND] [OPTIONS]

Commands:
  build       Build Docker image locally
  push        Push image to registry
  deploy      Deploy to Kubernetes
  help        Show this help message

Options:
  --image-name    Docker image name (default: movie-booking)
  --image-tag     Docker image tag (default: latest)
  --registry      Docker registry URL (e.g., docker.io/username)
  --namespace     Kubernetes namespace (default: movie-booking)
  --replicas      Number of replicas (default: 3)

Examples:
  $0 build
  $0 build --image-tag v1.0.0
  $0 push --registry docker.io/myusername
  $0 deploy --namespace production --replicas 5

EOF
    exit 1
}

# Parse command line arguments
parse_args() {
    while [[ $# -gt 0 ]]; do
        case $1 in
            --image-name)
                IMAGE_NAME="$2"
                shift 2
                ;;
            --image-tag)
                IMAGE_TAG="$2"
                shift 2
                ;;
            --registry)
                REGISTRY="$2"
                shift 2
                ;;
            --namespace)
                NAMESPACE="$2"
                shift 2
                ;;
            --replicas)
                REPLICAS="$2"
                shift 2
                ;;
            *)
                shift
                ;;
        esac
    done
}

# Build Docker image
build() {
    print_info "Building Docker image: $IMAGE_NAME:$IMAGE_TAG"
    
    # Check if Dockerfile exists
    if [ ! -f "$DOCKERFILE" ]; then
        print_error "Dockerfile not found at $DOCKERFILE"
        exit 1
    fi
    
    # Build image
    docker build \
        -f "$DOCKERFILE" \
        -t "$IMAGE_NAME:$IMAGE_TAG" \
        "$DOCKER_CONTEXT"
    
    if [ $? -eq 0 ]; then
        print_info "Docker image built successfully"
        docker images | grep "$IMAGE_NAME"
    else
        print_error "Docker build failed"
        exit 1
    fi
}

# Push image to registry
push() {
    if [ -z "$REGISTRY" ]; then
        print_error "Registry URL not provided. Use --registry option"
        usage
    fi
    
    print_info "Pushing image to registry: $REGISTRY"
    
    # Tag image with registry
    FULL_IMAGE_NAME="$REGISTRY/$IMAGE_NAME:$IMAGE_TAG"
    docker tag "$IMAGE_NAME:$IMAGE_TAG" "$FULL_IMAGE_NAME"
    
    print_info "Tagging as: $FULL_IMAGE_NAME"
    docker push "$FULL_IMAGE_NAME"
    
    if [ $? -eq 0 ]; then
        print_info "Image pushed successfully"
    else
        print_error "Push failed"
        exit 1
    fi
}

# Deploy to Kubernetes
deploy() {
    NAMESPACE="${NAMESPACE:-movie-booking}"
    REPLICAS="${REPLICAS:-3}"
    
    print_info "Deploying to Kubernetes"
    print_info "Namespace: $NAMESPACE"
    print_info "Replicas: $REPLICAS"
    
    # Check if kubectl is installed
    if ! command -v kubectl &> /dev/null; then
        print_error "kubectl not found. Please install kubectl"
        exit 1
    fi
    
    # Check cluster connectivity
    if ! kubectl cluster-info &> /dev/null; then
        print_error "Cannot connect to Kubernetes cluster"
        exit 1
    fi
    
    print_info "Connected to cluster: $(kubectl config current-context)"
    
    # Create namespace if it doesn't exist
    print_info "Creating namespace: $NAMESPACE"
    kubectl create namespace "$NAMESPACE" 2>/dev/null || print_warn "Namespace already exists"
    
    # Update image in deployment
    if [ ! -f "k8s/kustomization.yaml" ]; then
        print_error "k8s/kustomization.yaml not found"
        exit 1
    fi
    
    # Deploy using kustomize
    print_info "Deploying resources..."
    kubectl apply -k k8s/
    
    # Verify deployment
    print_info "Waiting for deployment to be ready..."
    kubectl rollout status deployment/movie-booking-app -n "$NAMESPACE" --timeout=5m
    
    if [ $? -eq 0 ]; then
        print_info "Deployment successful!"
        print_info "Checking pod status..."
        kubectl get pods -n "$NAMESPACE"
        
        print_info "Service endpoints:"
        kubectl get svc -n "$NAMESPACE"
    else
        print_error "Deployment verification failed"
        exit 1
    fi
}

# Main script logic
main() {
    if [ $# -eq 0 ]; then
        usage
    fi
    
    COMMAND=$1
    shift
    
    parse_args "$@"
    
    case $COMMAND in
        build)
            build
            ;;
        push)
            push
            ;;
        deploy)
            deploy
            ;;
        help)
            usage
            ;;
        *)
            print_error "Unknown command: $COMMAND"
            usage
            ;;
    esac
}

# Run main function
main "$@"
