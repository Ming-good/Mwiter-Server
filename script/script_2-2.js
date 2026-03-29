import http from 'k6/http';
import {check, sleep} from 'k6';
import {randomIntBetween} from 'https://jslib.k6.io/k6-utils/1.1.0/index.js'

export const options = {
  vus: 100,
  duration: '10s',
};

export default function() {
  const url ="http://localhost:8080/stocks/1/decrease/redis";

  const params = {
    headers: {
      'Content-Type': 'application/json',
    },
  };

  const res = http.post(url,null, params)

  sleep(1);

  check(res,{
    'status is 200': (r) => r.status ===200,
  })
}


