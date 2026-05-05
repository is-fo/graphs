#### *Create vector index:*
```
CREATE VECTOR INDEX account_embeddings IF NOT EXISTS
FOR (a:Account)
ON (a.embedding)
OPTIONS {indexConfig: {
`vector.dimensions`: 768,
`vector.similarity_function`: 'cosine'
}}
```
