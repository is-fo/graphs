#### *Create vector index on account:*
```
CREATE VECTOR INDEX account_embeddings IF NOT EXISTS
FOR (a:Account)
ON (a.embedding)
OPTIONS {indexConfig: {
`vector.dimensions`: 768,
`vector.similarity_function`: 'cosine'
}}
```

#### *Create vector index on transaction;*

```
CREATE VECTOR INDEX transaction_text_embeddings IF NOT EXISTS
FOR (t:Transaction)
ON (t.textEmbedding)
OPTIONS {indexConfig: {
`vector.dimensions`: 768,
`vector.similarity_function`: 'cosine'
}}
```
