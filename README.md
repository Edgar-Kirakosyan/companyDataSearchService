# Company Data Search Service

A Spring Boot service that searches UK Companies House, fetches structured company data, and returns it as JSON.


## Databse
The service starts on **http://localhost:8080**.

The database is H2. Data is stored in `./data/company_search.mv.db` in the project root and doesn't get rid of the cached info after restarting.



## API

### `POST /api/search`

Accepts one or more search queries and returns matching UK companies.

#### Request formatting

```json
{
  "queries": ["tesla"],
  "forceRefresh": false
}
```
The string after `quesries` is required but the `forceRefresh` is not required (default is false). We use `forceRefresh` if we want the most up to date information and not already looked up information (forces to look up the company again). More than one requests are looked up indepdendently.

#### Response

```json
{
  "results": {
    "tesla": [
      {
        "companyNumber": "03058989",
        "companyName": "TESLA LIMITED",
        "status": "Active",
        "companyType": "Private limited Company",
        "incorporatedOn": "19 May 1995",
        "dissolvedOn": null,
        "address": "Unit 1, Water Lane Industrial Estate, Storrington, West Sussex, RH20 3EA",
        "officers": [
          {
            "name": "BEGG, Michael Colin",
            "role": "Director",
            "appointedOn": "12 July 1995",
            "resignedOn": null,
            "nationality": "British",
            "dateOfBirth": "June 1953",
            "countryOfResidence": "England"
          }
        ],
        "personsWithSignificantControl": [
          {
            "name": "Begg, Michael Colin",
            "natureOfControl": "Has significant influence or control",
            "notifiedOn": "6 April 2016",
            "nationality": "British",
            "countryOfResidence": "England"
          }
        ]
      }
    ]
  },
  "servedFromCache": {
    "tesla": false
  }
}
```

The `servedFromCache` field tells you whether each result set was pulled from the database or freshly scraped.

#### Multiple queries in one call

```json
{
  "queries": ["tesla", "apple"],
  "forceRefresh": false
}
```

Results are returned under each query key in the `results` map.

#### curl example

```bash
curl -s -X POST http://localhost:8080/api/search \
  -H "Content-Type: application/json" \
  -d '{"queries": ["tesla"], "forceRefresh": false}'
```

---

## Caching strategy

Initially we check `search_cache` table for a matching entry. If the query exists and is less than 24 hours old, the stored company numbers are used to load records from the `companies` table and the result is returned without touching Companies House, by this making the waiting time much less and avoiding extra search in the database.

If the cache is missing or 24 hours have passed, the scraper runs, the results are written back to the database, and the `fetched_at` is updated.

I have implemented this because 24 hours is a reasonable long period of time for a company to change it's status in the webpage and gives the user the ability to see everything as new it is practically reasonable. However, the user can input `true` in the `forceRefresh` field and make the program refresh the search and give new results as well.

## Scraper politeness

We clearly identify the client and the purpose (client is Edgar and the purpose is educational project)

We have an 800ms gaps between HTTP requests

We stop after 100 companies per query regardless of how many pages are available.

## What was the hardest part?

Scraping was one of the hardest parts of the project because before I worked with Spring and Java generally but the way I had to implement this part of the code was new to me and I had some tough time teaching myself the details and going through resources to learn this part and I hope it works well. However, even though it was difficult I would say I enjoyed doing this part the most because this kind of snippets are what make me actually learn. These kind of new, hard, and interesting codes are what make me fall in love with programming. The next hardest part is this readme file because I decided to use non-conventional format for it and now I also have to get to learn this formatting's specifics and technical writing details for finishing this readme.

## What I didn't finish / would improve with more time
- **Retry logic with exponential backoff.** When the request fails for some reason we just give up on it, I could've developed a program that actually retries to ask for the data again with a bit more time interval.
- **Deduplication across queries.** As of now the program might ask for the same company through two different queries but this leads to some inconsistencies or more computation that could've been fixed.
- **Per-company freshness.** Now the program keeps track of the time the quesry has been made and not the company, so if another quesry is done at some point we might not refresh the company. The fix would be to implement a logic that keeps track of the timestamp of the company and not the quesry asking for it.
