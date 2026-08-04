import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import { environment } from '../../../environments/environment';

export interface DocumentUploadResponse {
  message?: string;
  fileName?: string;
  url?: string;
  filePath?: string;
  verificationDocUrl?: string;
}

@Injectable({
  providedIn: 'root'
})
export class DocumentService {
  private readonly apiUrl = `${environment.apiBaseUrl}/api/document`;

  constructor(private http: HttpClient) {}

  uploadPdf(file: File): Observable<string> {
    const formData = new FormData();
    formData.append('file', file, file.name);

    return this.http.post<DocumentUploadResponse>(`${this.apiUrl}/upload`, formData).pipe(
      map((res) => res.verificationDocUrl ?? res.url ?? res.filePath ?? '')
    );
  }
}
