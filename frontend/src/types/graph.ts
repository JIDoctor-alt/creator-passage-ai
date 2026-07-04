export interface GraphNodeVO {
  id: string
  label: string
  description: string
}

export interface GraphEdgeVO {
  from: string
  to: string
}

export interface GraphPipelineVO {
  graphName: string
  nodes: GraphNodeVO[]
  edges: GraphEdgeVO[]
  interruptNodes: string[]
}
