export type Collection = { id: number; name: string }
export type CollectionDetail = Collection & { description: string | null }
export type AuthTokens = { accessToken: string; refreshToken: string }
export type ProfileFields = { username: string; displayName: string; email: string }
export type Registration = ProfileFields & { rawPassword: string }
export type UserProfile = ProfileFields & { id: number; profileImage: Photo | null }
export type Coordinates = { x: number; y: number }
export type Dimensions = { width: number; height: number }

export type Placement = {
  id: number
  shelfId: number
  elementId: number
  coordinates: Coordinates
  dimensions: Dimensions
}

export type Kind = 'cards' | 'groups' | 'shelves' | 'notes'
export type NamedElement = { id: number; name: string; placement: Placement | null }
export type NoteElement = { id: number; name: string; description: string | null; type: string; collectionId: number }
export type Note = { id: number; description: string | null; placement: Placement | null; elements?: NoteElement[]; elementIds?: number[] }
export type Photo = { id: number; path: string }
export type PhotoDetail = Photo & { cardId: number | null; groupId: number | null; userId: number | null }
export type ShelfDetail = NamedElement & { description: string | null; innerPlacements: Placement[] }

type Details = { description: string | null; collectionId: number }

export type ElementDetails = {
  cards: NamedElement & Details & { photos: Photo[] }
  groups: NamedElement & Details & { cards: NamedElement[] }
  shelves: ShelfDetail
  notes: Note & Details
}

export type Element = {
  id: number
  name: string
  description: string | null
  kind: Kind
  placement: Placement
}

export type ElementInput = {
  name?: string
  description?: string
  shelfId?: number
  coordinates?: Coordinates
  dimensions?: Dimensions
}
